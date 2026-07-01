package gateway.omiga08_gateway.modules.api.controller;

import gateway.omiga08_gateway.common.security.AuthenticatedUser;
import gateway.omiga08_gateway.modules.api.dto.ApiKeyResponseDto;
import gateway.omiga08_gateway.modules.api.dto.CreateApiKeyRequestDto;
import gateway.omiga08_gateway.modules.api.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/keys")
@AllArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;


    @PostMapping
    public ResponseEntity<Map<String, String>> generateKey(
            @Valid @RequestBody CreateApiKeyRequestDto request) {

        Long companyId = getCurrentCompanyId();

        String rawKey = apiKeyService.generateApiKey(
                request.getApiServiceId(), companyId, request.getName());

        Map<String, String> response = Map.of(
                "apiKey", rawKey,
                "warning", "Save this key now. You will not be able to see it again."
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private Long getCurrentCompanyId() {
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return user.companyId();
    }

    @GetMapping
    public ResponseEntity<List<ApiKeyResponseDto>> listKeys() {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(apiKeyService.listKeysForCompany(companyId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revokeKey(@PathVariable Long id) {
        Long companyId = getCurrentCompanyId();
        apiKeyService.revokeKey(id, companyId);
        return ResponseEntity.noContent().build();
    }
}