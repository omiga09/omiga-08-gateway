package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.modules.api.dto.CreateRateLimitRequestDto;
import gateway.omiga08_gateway.modules.api.dto.RateLimitResponseDto;
import gateway.omiga08_gateway.modules.api.entity.ApiService;
import gateway.omiga08_gateway.modules.api.entity.RateLimit;
import gateway.omiga08_gateway.modules.api.repository.ApiServiceRepository;
import gateway.omiga08_gateway.modules.api.repository.RateLimitsRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Slf4j
@Service
@AllArgsConstructor
public class RateLimitServiceImpl implements RateLimitService{

    private final StringRedisTemplate redisTemplate;
    private final RateLimitsRepository rateLimitRepository;
    private final ApiServiceRepository apiServiceRepository;



        public boolean isAllowed(Long apiServiceId) {
            Optional<RateLimit> rateLimitOpt = rateLimitRepository.findByApiServiceId(apiServiceId);

            if (rateLimitOpt.isEmpty() || !rateLimitOpt.get().isActive()) {
                return true;
            }

            RateLimit rateLimit = rateLimitOpt.get();
            String redisKey = "ratelimit:service:" + apiServiceId;

            Long currentCount = redisTemplate.opsForValue().increment(redisKey);

            if (currentCount != null && currentCount == 1) {
                redisTemplate.expire(redisKey, Duration.ofSeconds(rateLimit.getWindowSeconds()));
            }

            boolean allowed = currentCount != null && currentCount <= rateLimit.getMaxRequests();

            if (!allowed) {
                log.warn("Rate limit exceeded for apiServiceId={}, count={}, max={}",
                        apiServiceId, currentCount, rateLimit.getMaxRequests());
            }

            return allowed;
        }

        @Transactional
        public RateLimitResponseDto createOrUpdate(Long companyId, CreateRateLimitRequestDto request) {

            ApiService apiService = apiServiceRepository
                    .findByIdAndCompanyId(request.getApiServiceId(), companyId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "API service not found or you don't have access to it"));

            RateLimit rateLimit = rateLimitRepository.findByApiServiceId(apiService.getId())
                    .orElse(RateLimit.builder().apiService(apiService).build());

            rateLimit.setMaxRequests(request.getMaxRequests());
            rateLimit.setWindowSeconds(request.getWindowSeconds());

            RateLimit saved = rateLimitRepository.save(rateLimit);

            log.info("Rate limit set for service id={}: {}req/{}s",
                    apiService.getId(), saved.getMaxRequests(), saved.getWindowSeconds());

            return toResponseDto(saved);
        }

        public List<RateLimitResponseDto> listForCompany(Long companyId) {
            return rateLimitRepository.findByApiService_Company_Id(companyId).stream()
                    .map(this::toResponseDto)
                    .collect(Collectors.toList());
        }

        @Transactional
        public RateLimitResponseDto toggleActive(Long rateLimitId, Long companyId) {
            RateLimit rateLimit = rateLimitRepository.findById(rateLimitId)
                    .orElseThrow(() -> new IllegalArgumentException("Rate limit not found"));

            if (!rateLimit.getApiService().getCompany().getId().equals(companyId)) {
                throw new IllegalArgumentException("Rate limit not found or you don't have access to it");
            }

            rateLimit.setActive(!rateLimit.isActive());
            RateLimit updated = rateLimitRepository.save(rateLimit);

            return toResponseDto(updated);
        }

        @Transactional
        public void delete(Long rateLimitId, Long companyId) {
            RateLimit rateLimit = rateLimitRepository.findById(rateLimitId)
                    .orElseThrow(() -> new IllegalArgumentException("Rate limit not found"));

            if (!rateLimit.getApiService().getCompany().getId().equals(companyId)) {
                throw new IllegalArgumentException("Rate limit not found or you don't have access to it");
            }

            rateLimitRepository.delete(rateLimit);
        }

        private RateLimitResponseDto toResponseDto(RateLimit rateLimit) {
            return RateLimitResponseDto.builder()
                    .id(rateLimit.getId())
                    .apiServiceId(rateLimit.getApiService().getId())
                    .apiServiceName(rateLimit.getApiService().getName())
                    .maxRequests(rateLimit.getMaxRequests())
                    .windowSeconds(rateLimit.getWindowSeconds())
                    .active(rateLimit.isActive())
                    .build();
        }
    }
