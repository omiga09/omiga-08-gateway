package gateway.omiga08_gateway.modules.api.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;


@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestLogResponseDto {
    private String requestId;
    private Long apiServiceId;
    private String method;
    private String path;
    private Integer statusCode;
    private Long responseTimeMs;
    private String sourceIp;
    private String errorMessage;
    private Instant timestamp;
}