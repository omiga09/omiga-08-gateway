package gateway.omiga08_gateway.modules.api.service;

import gateway.omiga08_gateway.modules.api.dto.CreateRateLimitRequestDto;
import gateway.omiga08_gateway.modules.api.dto.RateLimitResponseDto;

import java.util.List;

public interface RateLimitService {
    boolean isAllowed(Long apiServiceId);
    RateLimitResponseDto createOrUpdate(Long companyId, CreateRateLimitRequestDto request);
    List<RateLimitResponseDto> listForCompany(Long companyId);
    RateLimitResponseDto toggleActive(Long rateLimitId, Long companyId);
    void delete(Long rateLimitId, Long companyId);
}
