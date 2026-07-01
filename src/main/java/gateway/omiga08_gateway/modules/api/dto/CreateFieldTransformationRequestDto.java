package gateway.omiga08_gateway.modules.api.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateFieldTransformationRequestDto {

    @NotNull(message = "API service ID is required")
    private Long apiServiceId;

    @NotBlank(message = "Source field name is required")
    private String sourceFieldName;

    @NotBlank(message = "Target field name is required")
    private String targetFieldName;

    private boolean applyToRequest;
    private boolean applyToResponse;
}