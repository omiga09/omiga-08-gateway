package gateway.omiga08_gateway.modules.api.dto;


import gateway.omiga08_gateway.enums.TransformationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class CreateTransformationRuleRequestDto {

    @NotNull(message = "API service ID is required")
    private Long apiServiceId;

    @NotNull(message = "Transformation type is required")
    private TransformationType type;

    @NotBlank(message = "Header name is required")
    private String headerName;

    private String headerValue;
}