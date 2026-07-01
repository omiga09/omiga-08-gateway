package gateway.omiga08_gateway.modules.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.List;


@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiServiceResponseDto {
    private Long id;
    private String name;
    private String version;
    private String basePath;
    private String backendUrl;
    private String description;
    private List<String> allowedMethods;
    private String visibility;
    private String healthCheckUrl;
    private int connectTimeoutMs;
    private int readTimeoutMs;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}