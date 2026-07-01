package gateway.omiga08_gateway.common.security;

public record AuthenticatedUser(
        String email,
        Long companyId,
        String role
) {}
