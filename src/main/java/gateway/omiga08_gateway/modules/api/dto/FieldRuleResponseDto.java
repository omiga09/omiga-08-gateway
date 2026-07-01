package gateway.omiga08_gateway.modules.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldRuleResponseDto {
    private Long id;
    private String sourceFieldName;
    private String targetFieldName;
    private boolean applyToRequest;
    private boolean applyToResponse;
    private boolean active;
}