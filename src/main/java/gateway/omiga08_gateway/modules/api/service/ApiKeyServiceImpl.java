package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.modules.api.dto.ApiKeyResponseDto;
import gateway.omiga08_gateway.modules.api.entity.ApiKey;
import gateway.omiga08_gateway.modules.api.entity.ApiService;
import gateway.omiga08_gateway.modules.api.repository.ApiKeyRepository;
import gateway.omiga08_gateway.modules.api.repository.ApiServiceRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ApiKeyServiceImpl implements ApiKeyService{

    private static final String KEY_PREFIX_LABEL = "omg_";
    private final SecureRandom secureRandom = new SecureRandom();
    private final ApiKeyRepository apiKeyRepository;
    private final ApiServiceRepository apiServiceRepository;


    @Transactional
    public String generateApiKey(Long apiServiceId, Long companyId, String keyName) {

        ApiService apiService = apiServiceRepository
                .findByIdAndCompanyId(apiServiceId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "API service not found or you don't have access to it"));

        String rawKey = generateRawKey();
        String keyPrefix = rawKey.substring(0, 12);
        String keyHash = BCrypt.hashpw(rawKey, BCrypt.gensalt(12));

        ApiKey apiKey = ApiKey.builder()
                .apiService(apiService)
                .name(keyName)
                .keyHash(keyHash)
                .keyPrefix(keyPrefix)
                .build();

        apiKeyRepository.save(apiKey);

        log.info("API key generated for service id={}, prefix={}", apiServiceId, keyPrefix);

        return rawKey;
    }

    public boolean isValidKey(String rawKey, Long apiServiceId) {
        return apiKeyRepository.findByApiServiceId(apiServiceId).stream()
                .filter(ApiKey::isActive)
                .filter(key -> key.getExpiresAt() == null
                        || key.getExpiresAt().isAfter(Instant.now()))
                .anyMatch(key -> BCrypt.checkpw(rawKey, key.getKeyHash()));
    }

    private String generateRawKey() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        return KEY_PREFIX_LABEL + encoded;
    }

    public List<ApiKeyResponseDto> listKeysForCompany(Long companyId) {
        return apiKeyRepository.findByApiService_Company_Id(companyId).stream()
                .map(key -> ApiKeyResponseDto.builder()
                        .id(key.getId())
                        .name(key.getName())
                        .keyPrefix(key.getKeyPrefix())
                        .apiServiceId(key.getApiService().getId())
                        .apiServiceName(key.getApiService().getName())
                        .active(key.isActive())
                        .lastUsedAt(key.getLastUsedAt())
                        .createdAt(key.getCreatedAt())
                        .expiresAt(key.getExpiresAt())
                        .build())
                .collect(Collectors.toList());
    }

    public void revokeKey(Long keyId, Long companyId) {
        ApiKey apiKey = apiKeyRepository.findById(keyId)
                .orElseThrow(() -> new IllegalArgumentException("API key not found"));

        if (!apiKey.getApiService().getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException("API key not found or you don't have access to it");
        }

        apiKey.setActive(false);
        apiKeyRepository.save(apiKey);
    }
}