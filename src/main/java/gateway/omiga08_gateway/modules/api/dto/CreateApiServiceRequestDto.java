package gateway.omiga08_gateway.modules.api.dto;

import gateway.omiga08_gateway.enums.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import java.util.List;


@Getter
@Setter
public class CreateApiServiceRequestDto {

    @NotBlank(message = "Service name is required")
    private String name;

    private String version;

    @NotBlank(message = "Base path is required")
    @Pattern(regexp = "^/[a-zA-Z0-9-_/]*$",
            message = "Base path must start with / and contain only letters, numbers, hyphens")
    private String basePath;

    @NotBlank(message = "Backend URL is required")
    @Pattern(regexp = "^https?://.*",
            message = "Backend URL must start with http:// or https://")
    private String backendUrl;

    private String description;

    @NotEmpty(message = "At least one HTTP method must be allowed")
    private List<String> allowedMethods;

    private Visibility visibility;

    private String healthCheckUrl;

    @Positive(message = "Connect timeout must be positive")
    private Integer connectTimeoutMs;

    @Positive(message = "Read timeout must be positive")
    private Integer readTimeoutMs;
}