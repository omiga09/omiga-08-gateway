package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.modules.api.entity.ApiService;
import gateway.omiga08_gateway.modules.api.repository.ApiServiceRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Enumeration;


@Slf4j
@Service
@AllArgsConstructor
public class RoutingServiceImpl implements RoutingService {

    private final ApiServiceRepository apiServiceRepository;
    private final RateLimitService rateLimitService;
    private final RequestLogService requestLogService;
    private final ApiKeyService apiKeyService;
    private final  LoadBalancerService loadBalancerService;
    private final TransformationService transformationService;


    public ResponseEntity<String> route(
            String fullPath, HttpMethod method, HttpServletRequest request, String body) {

        long startTime = System.currentTimeMillis();
        String requestId = requestLogService.generateRequestId();
        String sourceIp = request.getRemoteAddr();
        String pathWithoutGatewayPrefix = fullPath.replaceFirst("^/api/gateway|^/gateway", "");

        ApiService apiService = findMatchingService(pathWithoutGatewayPrefix);
        String apiKey = request.getHeader("X-API-Key");


        if (apiService == null) {
            long elapsed = System.currentTimeMillis() - startTime;
            requestLogService.logRequest(requestId, null, null, method.name(),
                    pathWithoutGatewayPrefix, 404, elapsed, sourceIp,
                    "No matching service found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"error\": \"No API service found for this path\"}");
        }

        Long companyId = apiService.getCompany().getId();
        Long apiServiceId = apiService.getId();

        if (!apiService.isActive()) {
            long elapsed = System.currentTimeMillis() - startTime;
            requestLogService.logRequest(requestId, companyId, apiServiceId, method.name(),
                    pathWithoutGatewayPrefix, 503, elapsed, sourceIp,
                    "Service is inactive");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("{\"error\": \"This service is currently unavailable\"}");
        }

        if (apiKey == null || apiKey.isBlank()) {
            long elapsed = System.currentTimeMillis() - startTime;
            requestLogService.logRequest(requestId, companyId, apiServiceId, method.name(),
                    pathWithoutGatewayPrefix, 401, elapsed, sourceIp,
                    "Missing API key");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"error\": \"API key is required\"}");
        }

        if (!apiKeyService.isValidKey(apiKey, apiServiceId)) {
            long elapsed = System.currentTimeMillis() - startTime;
            requestLogService.logRequest(requestId, companyId, apiServiceId, method.name(),
                    pathWithoutGatewayPrefix, 401, elapsed, sourceIp,
                    "Invalid API key");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"error\": \"Invalid API key\"}");
        }

        if (!isMethodAllowed(apiService, method)) {
            long elapsed = System.currentTimeMillis() - startTime;
            requestLogService.logRequest(requestId, companyId, apiServiceId, method.name(),
                    pathWithoutGatewayPrefix, 405, elapsed, sourceIp,
                    "Method not allowed");
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                    .body("{\"error\": \"This HTTP method is not allowed for this service\"}");
        }

        if (!rateLimitService.isAllowed(apiService.getId())) {
            long elapsed = System.currentTimeMillis() - startTime;
            requestLogService.logRequest(requestId, companyId, apiServiceId, method.name(),
                    pathWithoutGatewayPrefix, 429, elapsed, sourceIp,
                    "Rate limit exceeded");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("{\"error\": \"Rate limit exceeded. Please try again later.\"}");
        }

        String remainingPath = pathWithoutGatewayPrefix.substring(apiService.getBasePath().length());

        String selectedBackendUrl = loadBalancerService.selectBackendUrl(
                apiService.getId(), apiService.getBackendUrl());

        String targetUrl = selectedBackendUrl + remainingPath;

        log.info("[{}] Routing {} {} -> {}", requestId, method, pathWithoutGatewayPrefix, targetUrl);

        ResponseEntity<String> response = forwardRequest(apiService, targetUrl, method, request, body);

        long elapsed = System.currentTimeMillis() - startTime;
        requestLogService.logRequest(requestId, companyId, apiServiceId, method.name(),
                pathWithoutGatewayPrefix, response.getStatusCode().value(), elapsed, sourceIp,
                response.getStatusCode().isError() ? "Backend error" : null);

        return response;
    }

    private ApiService findMatchingService(String path) {
        return apiServiceRepository.findAll().stream()
                .filter(service -> path.startsWith(service.getBasePath()))
                .findFirst()
                .orElse(null);
    }

    private boolean isMethodAllowed(ApiService apiService, HttpMethod method) {
        String[] methods = apiService.getAllowedMethods().split(",");
        for (String m : methods) {
            if (m.trim().equalsIgnoreCase(method.name())) {
                return true;
            }
        }
        return false;
    }

    private ResponseEntity<String> forwardRequest(
            ApiService apiService, String targetUrl, HttpMethod method,
            HttpServletRequest originalRequest, String body) {

        try {
            RestClient restClient = RestClient.builder().build();

            HttpHeaders headers = copyHeaders(originalRequest);
            transformationService.applyRequestTransformations(apiService.getId(), headers);

            String transformedRequestBody = transformationService
                    .transformRequestBody(apiService.getId(), body);

            RestClient.RequestBodySpec requestSpec = restClient
                    .method(method)
                    .uri(targetUrl)
                    .headers(h -> h.addAll(headers));

            ResponseEntity<String> response;

            if (transformedRequestBody != null && !transformedRequestBody.isBlank()) {
                response = requestSpec.body(transformedRequestBody).retrieve().toEntity(String.class);
            } else {
                response = requestSpec.retrieve().toEntity(String.class);
            }

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.addAll(response.getHeaders());
            transformationService.applyResponseTransformations(apiService.getId(), responseHeaders);

            String transformedResponseBody = transformationService
                    .transformResponseBody(apiService.getId(), response.getBody());

            log.info("Backend responded: {} for {}", response.getStatusCode(), targetUrl);

            return ResponseEntity.status(response.getStatusCode())
                    .headers(responseHeaders)
                    .body(transformedResponseBody);

        } catch (Exception e) {
            log.error("Failed to forward request to backend: {}", targetUrl, e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("{\"error\": \"Failed to reach backend service\"}");
        }
    }


    private HttpHeaders copyHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();

        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();

            if (headerName.equalsIgnoreCase("host")
                    || headerName.equalsIgnoreCase("content-length")) {
                continue;
            }

            headers.add(headerName, request.getHeader(headerName));
        }
        return headers;
    }
}