package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.enums.Visibility;
import gateway.omiga08_gateway.modules.api.dto.ApiDocumentationDto;
import gateway.omiga08_gateway.modules.api.dto.ApiServiceResponseDto;
import gateway.omiga08_gateway.modules.api.dto.CreateApiServiceRequestDto;
import gateway.omiga08_gateway.modules.api.entity.ApiService;
import gateway.omiga08_gateway.modules.api.repository.ApiServiceRepository;
import gateway.omiga08_gateway.modules.company.entity.Company;
import gateway.omiga08_gateway.modules.company.repository.CompanyRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
@AllArgsConstructor
public class ApiServiceServiceImpl implements ApiServiceService{

    private final ApiServiceRepository apiServiceRepository;
    private final CompanyRepository companyRepository;


    @Transactional
    public ApiServiceResponseDto createService(
            Long companyId, CreateApiServiceRequestDto request) {

        log.info("Creating new API service '{}' for company id={}", request.getName(), companyId);

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));

        if (apiServiceRepository.existsByBasePath(request.getBasePath())) {
            throw new IllegalArgumentException(
                    "This base path is already in use: " + request.getBasePath());
        }

        ApiService apiService = ApiService.builder()
                .company(company)
                .name(request.getName())
                .version(request.getVersion() != null ? request.getVersion() : "v1")
                .basePath(request.getBasePath())
                .backendUrl(request.getBackendUrl())
                .description(request.getDescription())
                .allowedMethods(String.join(",", request.getAllowedMethods()))
                .visibility(request.getVisibility() != null
                        ? request.getVisibility() : Visibility.PRIVATE)
                .healthCheckUrl(request.getHealthCheckUrl())
                .connectTimeoutMs(request.getConnectTimeoutMs() != null
                        ? request.getConnectTimeoutMs() : 5000)
                .readTimeoutMs(request.getReadTimeoutMs() != null
                        ? request.getReadTimeoutMs() : 10000)
                .build();

        ApiService saved = apiServiceRepository.save(apiService);

        log.info("API service created: id={}, basePath={}", saved.getId(), saved.getBasePath());

        return toResponseDto(saved);
    }

    public List<ApiServiceResponseDto> listServices(Long companyId) {
        return apiServiceRepository.findByCompanyId(companyId)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public ApiServiceResponseDto getService(Long serviceId, Long companyId) {
        ApiService apiService = apiServiceRepository
                .findByIdAndCompanyId(serviceId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "API service not found or you don't have access to it"));

        return toResponseDto(apiService);
    }


    @Transactional
    public ApiServiceResponseDto updateService(
            Long serviceId, Long companyId, CreateApiServiceRequestDto request) {

        ApiService apiService = apiServiceRepository
                .findByIdAndCompanyId(serviceId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "API service not found or you don't have access to it"));


        if (!apiService.getBasePath().equals(request.getBasePath())
                && apiServiceRepository.existsByBasePath(request.getBasePath())) {
            throw new IllegalArgumentException(
                    "This base path is already in use: " + request.getBasePath());
        }

        apiService.setName(request.getName());
        apiService.setVersion(request.getVersion() != null ? request.getVersion() : "v1");
        apiService.setBasePath(request.getBasePath());
        apiService.setBackendUrl(request.getBackendUrl());
        apiService.setDescription(request.getDescription());
        apiService.setAllowedMethods(String.join(",", request.getAllowedMethods()));
        apiService.setVisibility(request.getVisibility() != null
                ? request.getVisibility() : apiService.getVisibility());
        apiService.setHealthCheckUrl(request.getHealthCheckUrl());

        if (request.getConnectTimeoutMs() != null) {
            apiService.setConnectTimeoutMs(request.getConnectTimeoutMs());
        }
        if (request.getReadTimeoutMs() != null) {
            apiService.setReadTimeoutMs(request.getReadTimeoutMs());
        }

        ApiService updated = apiServiceRepository.save(apiService);

        log.info("API service updated: id={}", updated.getId());

        return toResponseDto(updated);
    }

    @Transactional
    public void deleteService(Long serviceId, Long companyId) {
        ApiService apiService = apiServiceRepository
                .findByIdAndCompanyId(serviceId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "API service not found or you don't have access to it"));

        apiServiceRepository.delete(apiService);
        log.info("API service deleted: id={}", serviceId);
    }

    @Transactional
    public ApiServiceResponseDto toggleActive(Long serviceId, Long companyId) {
        ApiService apiService = apiServiceRepository
                .findByIdAndCompanyId(serviceId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "API service not found or you don't have access to it"));

        apiService.setActive(!apiService.isActive());
        ApiService updated = apiServiceRepository.save(apiService);

        log.info("API service active status toggled: id={}, active={}",
                updated.getId(), updated.isActive());

        return toResponseDto(updated);
    }

    private ApiServiceResponseDto toResponseDto(ApiService apiService) {
        return ApiServiceResponseDto.builder()
                .id(apiService.getId())
                .name(apiService.getName())
                .version(apiService.getVersion())
                .basePath(apiService.getBasePath())
                .backendUrl(apiService.getBackendUrl())
                .description(apiService.getDescription())
                .allowedMethods(Arrays.asList(apiService.getAllowedMethods().split(",")))
                .visibility(apiService.getVisibility().name())
                .healthCheckUrl(apiService.getHealthCheckUrl())
                .connectTimeoutMs(apiService.getConnectTimeoutMs())
                .readTimeoutMs(apiService.getReadTimeoutMs())
                .active(apiService.isActive())
                .createdAt(apiService.getCreatedAt())
                .updatedAt(apiService.getUpdatedAt())
                .build();
    }

    public List<ApiDocumentationDto> getPublicDocumentation(Long companyId) {
        return apiServiceRepository.findByCompanyId(companyId)
                .stream()
                .filter(ApiService::isActive)
                .filter(s -> s.getVisibility() == Visibility.PUBLIC)
                .map(this::toDocumentationDto)
                .collect(Collectors.toList());
    }

    private ApiDocumentationDto toDocumentationDto(ApiService apiService) {
        return ApiDocumentationDto.builder()
                .name(apiService.getName())
                .version(apiService.getVersion())
                .basePath(apiService.getBasePath())
                .description(apiService.getDescription())
                .allowedMethods(Arrays.asList(apiService.getAllowedMethods().split(",")))
                .fullGatewayUrl("/api/gateway" + apiService.getBasePath())
                .requiresApiKey(true)
                .build();
    }
}