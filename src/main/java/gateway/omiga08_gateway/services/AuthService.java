package gateway.omiga08_gateway.services;

import gateway.omiga08_gateway.modules.company.dto.RegisterRequestDto;
import gateway.omiga08_gateway.modules.company.dto.RegisterResponseDto;
import gateway.omiga08_gateway.modules.user.dto.ForgotPasswordRequestDto;
import gateway.omiga08_gateway.modules.user.dto.LoginRequestDto;
import gateway.omiga08_gateway.modules.user.dto.LoginResponseDto;
import gateway.omiga08_gateway.modules.user.dto.ResetPasswordRequestDto;

public interface AuthService {
    RegisterResponseDto register(RegisterRequestDto request);
    LoginResponseDto login(LoginRequestDto request);
    void requestPasswordReset(ForgotPasswordRequestDto request);
    void resetPassword(ResetPasswordRequestDto request);

}
