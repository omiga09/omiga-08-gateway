package gateway.omiga08_gateway.modules.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateApiKeyRequestDto {

    @NotNull(message = "API service ID is required")
    private Long apiServiceId;

    @NotBlank(message = "Key name is required")
    private String name;
}