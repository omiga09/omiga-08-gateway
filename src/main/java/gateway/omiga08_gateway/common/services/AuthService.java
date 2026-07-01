package gateway.omiga08_gateway.common.services;



import gateway.omiga08_gateway.modules.api.service.EmailService;
import gateway.omiga08_gateway.modules.user.repository.PasswordResetTokenRepository;
import gateway.omiga08_gateway.modules.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@AllArgsConstructor
public class AuthService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


  }