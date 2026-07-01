package gateway.omiga08_gateway.modules.api.service;

import gateway.omiga08_gateway.modules.api.dto.ApiKeyResponseDto;
import java.util.List;

public interface ApiKeyService {
    String generateApiKey(Long apiServiceId, Long companyId, String keyName);
    boolean isValidKey(String rawKey, Long apiServiceId);
    List<ApiKeyResponseDto> listKeysForCompany(Long companyId);
    void revokeKey(Long keyId, Long companyId);
}
