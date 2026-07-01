package gateway.omiga08_gateway.modules.api.controller;

import gateway.omiga08_gateway.modules.api.service.RoutingService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;


@Slf4j
@RestController
@RequestMapping("/gateway")
@AllArgsConstructor
public class RoutingController {

    private final RoutingService routingService;

    @RequestMapping(
            value = "/**",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE,
                    RequestMethod.PATCH})
    public ResponseEntity<String> routeRequest(
            HttpServletRequest request,
            @RequestBody(required = false) String body) {

        String fullPath = request.getRequestURI();
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        log.info("Incoming request: {} {}", method, fullPath);

        return routingService.route(fullPath, method, request, body);
    }
}