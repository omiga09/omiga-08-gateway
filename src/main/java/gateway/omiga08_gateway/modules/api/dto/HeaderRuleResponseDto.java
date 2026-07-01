package gateway.omiga08_gateway.modules.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeaderRuleResponseDto {
    private Long id;
    private String type;
    private String headerName;
    private String headerValue;
    private boolean active;
}