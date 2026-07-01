package gateway.omiga08_gateway.modules.api.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.List;


@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiDocumentationDto {
    private String name;
    private String version;
    private String basePath;
    private String description;
    private List<String> allowedMethods;
    private String fullGatewayUrl;
    private boolean requiresApiKey;
}