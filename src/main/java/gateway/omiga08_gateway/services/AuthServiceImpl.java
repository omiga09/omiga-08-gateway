package gateway.omiga08_gateway.services;

import gateway.omiga08_gateway.enums.Role;
import gateway.omiga08_gateway.modules.api.service.EmailService;
import gateway.omiga08_gateway.modules.company.dto.RegisterRequestDto;
import gateway.omiga08_gateway.modules.company.dto.RegisterResponseDto;
import gateway.omiga08_gateway.modules.company.entity.Company;
import gateway.omiga08_gateway.modules.company.repository.CompanyRepository;
import gateway.omiga08_gateway.modules.user.dto.ForgotPasswordRequestDto;
import gateway.omiga08_gateway.modules.user.dto.LoginRequestDto;
import gateway.omiga08_gateway.modules.user.dto.LoginResponseDto;
import gateway.omiga08_gateway.modules.user.dto.ResetPasswordRequestDto;
import gateway.omiga08_gateway.modules.user.entity.PasswordResetToken;
import gateway.omiga08_gateway.modules.user.entity.User;
import gateway.omiga08_gateway.modules.user.repository.PasswordResetTokenRepository;
import gateway.omiga08_gateway.modules.user.repository.UserRepository;
import gateway.omiga08_gateway.common.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.UUID;


@Slf4j
@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService{

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;


    @Transactional
    public RegisterResponseDto register(RegisterRequestDto request) {

        log.info("Registering new company: {}", request.getCompanyName());

        if (companyRepository.existsByEmail(request.getCompanyEmail())) {
            throw new IllegalArgumentException(
                    "A company with this email already exists");
        }
        if (userRepository.existsByEmail(request.getAdminEmail())) {
            throw new IllegalArgumentException(
                    "A user with this email already exists");
        }
        String slug = generateSlug(request.getCompanyName());

        if (companyRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException(
                    "A company with a similar name already exists");
        }
        Company company = Company.builder()
                .name(request.getCompanyName())
                .slug(slug)
                .email(request.getCompanyEmail())
                .contactPerson(request.getContactPerson())
                .build();

        Company savedCompany = companyRepository.save(company);

        log.info("Company created: id={}, slug={}", savedCompany.getId(), savedCompany.getSlug());

        User adminUser = User.builder()
                .email(request.getAdminEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.COMPANY_ADMIN)
                .company(savedCompany)
                .build();

        userRepository.save(adminUser);

        log.info("Admin user created for company: {}", savedCompany.getSlug());

        return RegisterResponseDto.builder()
                .companyId(savedCompany.getId())
                .companyName(savedCompany.getName())
                .companySlug(savedCompany.getSlug())
                .adminEmail(adminUser.getEmail())
                .message("Company registered successfully. Please log in to continue.")
                .build();
    }

    private String generateSlug(String companyName) {
        return companyName
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-");
    }


    public LoginResponseDto login(LoginRequestDto request) {

        log.info("Login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!user.isEnabled()) {
            log.warn("Login attempt for disabled account: {}", request.getEmail());
            throw new IllegalArgumentException("This account has been disabled");
        }

        if (!user.getCompany().isActive()) {
            log.warn("Login attempt for inactive company: {}", user.getCompany().getSlug());
            throw new IllegalArgumentException("This company account is not active");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Invalid password attempt for email: {}", request.getEmail());
            throw new IllegalArgumentException("Invalid email or password");
        }

        user.setLastLoginAt(java.time.Instant.now());
        userRepository.save(user);

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getCompany().getId(),
                user.getRole().name()
        );

        log.info("Login successful for email: {}, company: {}",
                request.getEmail(), user.getCompany().getSlug());

        return LoginResponseDto.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .companyName(user.getCompany().getName())
                .companySlug(user.getCompany().getSlug())
                .expiresInSeconds(jwtService.getExpirationMs() / 1000)
                .build();
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequestDto request) {

        log.info("Password reset requested for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            log.warn("Password reset requested for non-existent email: {}", request.getEmail());
            return;
        }

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .token(token)
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        passwordResetTokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(user.getEmail(), token);

        log.info("Password reset token generated for user: {}", user.getEmail());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequestDto request) {

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByToken(request.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("This reset link has already been used");
        }

        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("This reset link has expired");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("Password reset successfully for user: {}", user.getEmail());
    }

}