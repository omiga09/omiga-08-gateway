package gateway.omiga08_gateway.modules.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {
    private String token;
    private String email;
    private String role;
    private String companyName;
    private String companySlug;
    private long expiresInSeconds;
}