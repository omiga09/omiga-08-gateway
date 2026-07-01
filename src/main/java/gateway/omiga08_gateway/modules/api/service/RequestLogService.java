package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.modules.api.dto.AnalyticsSummaryDto;
import gateway.omiga08_gateway.modules.api.dto.RequestLogResponseDto;
import gateway.omiga08_gateway.modules.api.entity.RequestLog;
import gateway.omiga08_gateway.modules.api.repository.RequestLogRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;


@Slf4j
@Service
@AllArgsConstructor
public class RequestLogService{

    private final RequestLogRepository requestLogRepository;

    public String generateRequestId() {
        return UUID.randomUUID().toString();
    }

    @Async
    public void logRequest(
            String requestId,
            Long companyId,
            Long apiServiceId,
            String method,
            String path,
            Integer statusCode,
            long responseTimeMs,
            String sourceIp,
            String errorMessage) {

        try {
            RequestLog log = RequestLog.builder()
                    .requestId(requestId)
                    .companyId(companyId)
                    .apiServiceId(apiServiceId)
                    .method(method)
                    .path(path)
                    .statusCode(statusCode)
                    .responseTimeMs(responseTimeMs)
                    .sourceIp(sourceIp)
                    .errorMessage(errorMessage)
                    .timestamp(Instant.now())
                    .build();

            requestLogRepository.save(log);

        } catch (Exception e) {
            RequestLogService.log.error("Failed to save request log", e);
        }
    }

    public Page<RequestLogResponseDto> getLogsForCompany(Long companyId, int page, int size) {
        Page<RequestLog> logs = requestLogRepository.findByCompanyIdOrderByTimestampDesc(
                companyId, PageRequest.of(page, size));

        return logs.map(this::toResponseDto);
    }

    public AnalyticsSummaryDto getSummary(Long companyId, int lastHours) {
        Instant end = Instant.now();
        Instant start = end.minus(Duration.ofHours(lastHours));

        long total = requestLogRepository.countByCompanyIdAndTimestampBetween(
                companyId, start, end);

        long errors = requestLogRepository
                .countByCompanyIdAndStatusCodeGreaterThanEqualAndTimestampBetween(
                        companyId, 400, start, end);

        double errorRate = total > 0 ? (errors * 100.0 / total) : 0.0;

        return AnalyticsSummaryDto.builder()
                .totalRequests(total)
                .errorRequests(errors)
                .errorRatePercentage(Math.round(errorRate * 100) / 100.0)
                .build();
    }

    private RequestLogResponseDto toResponseDto(RequestLog log) {
        return RequestLogResponseDto.builder()
                .requestId(log.getRequestId())
                .apiServiceId(log.getApiServiceId())
                .method(log.getMethod())
                .path(log.getPath())
                .statusCode(log.getStatusCode())
                .responseTimeMs(log.getResponseTimeMs())
                .sourceIp(log.getSourceIp())
                .errorMessage(log.getErrorMessage())
                .timestamp(log.getTimestamp())
                .build();
    }
}