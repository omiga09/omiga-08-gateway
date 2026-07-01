package gateway.omiga08_gateway.modules.company.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponseDto {
    private Long companyId;
    private String companyName;
    private String companySlug;
    private String adminEmail;
    private String message;
}