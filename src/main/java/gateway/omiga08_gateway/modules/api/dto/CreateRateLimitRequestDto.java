package gateway.omiga08_gateway.modules.api.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRateLimitRequestDto {

    @NotNull(message = "API service ID is required")
    private Long apiServiceId;

    @NotNull(message = "Max requests is required")
    @Positive(message = "Max requests must be positive")
    private Integer maxRequests;

    @NotNull(message = "Window seconds is required")
    @Positive(message = "Window seconds must be positive")
    private Integer windowSeconds;
}