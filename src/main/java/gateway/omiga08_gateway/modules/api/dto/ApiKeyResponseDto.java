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
public class ApiKeyResponseDto {
    private Long id;
    private String name;
    private String keyPrefix;
    private Long apiServiceId;
    private String apiServiceName;
    private boolean active;
    private Instant lastUsedAt;
    private Instant createdAt;
    private Instant expiresAt;
}