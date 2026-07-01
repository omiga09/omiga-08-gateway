package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.modules.api.dto.ApiDocumentationDto;
import gateway.omiga08_gateway.modules.api.dto.ApiServiceResponseDto;
import gateway.omiga08_gateway.modules.api.dto.CreateApiServiceRequestDto;
import java.util.List;


public interface ApiServiceService {
    ApiServiceResponseDto createService(Long companyId, CreateApiServiceRequestDto request);
    List<ApiServiceResponseDto> listServices(Long companyId);
    ApiServiceResponseDto getService(Long serviceId, Long companyId);
    ApiServiceResponseDto updateService(Long serviceId, Long companyId, CreateApiServiceRequestDto request);
    void deleteService(Long serviceId, Long companyId);
    ApiServiceResponseDto toggleActive(Long serviceId, Long companyId);
    List<ApiDocumentationDto> getPublicDocumentation(Long companyId);
}