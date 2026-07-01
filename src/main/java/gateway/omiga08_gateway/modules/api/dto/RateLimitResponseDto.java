package gateway.omiga08_gateway.modules.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitResponseDto {
    private Long id;
    private Long apiServiceId;
    private String apiServiceName;
    private int maxRequests;
    private int windowSeconds;
    private boolean active;
}