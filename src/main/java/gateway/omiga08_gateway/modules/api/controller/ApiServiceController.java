package gateway.omiga08_gateway.modules.api.controller;

import gateway.omiga08_gateway.common.security.AuthenticatedUser;
import gateway.omiga08_gateway.modules.api.dto.ApiServiceResponseDto;
import gateway.omiga08_gateway.modules.api.dto.CreateApiServiceRequestDto;
import gateway.omiga08_gateway.modules.api.service.ApiServiceService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/services")
public class ApiServiceController {

    private final ApiServiceService apiServiceService;

    public ApiServiceController(ApiServiceService apiServiceService) {
        this.apiServiceService = apiServiceService;
    }


    @PostMapping
    public ResponseEntity<ApiServiceResponseDto> createService(
            @Valid @RequestBody CreateApiServiceRequestDto request) {
        Long companyId = getCurrentCompanyId();
        ApiServiceResponseDto response = apiServiceService.createService(companyId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ApiServiceResponseDto>> listServices() {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(apiServiceService.listServices(companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiServiceResponseDto> getService(@PathVariable Long id) {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(apiServiceService.getService(id, companyId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiServiceResponseDto> updateService(
            @PathVariable Long id,
            @Valid @RequestBody CreateApiServiceRequestDto request) {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(apiServiceService.updateService(id, companyId, request));
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<ApiServiceResponseDto> toggleActive(@PathVariable Long id) {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(apiServiceService.toggleActive(id, companyId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        Long companyId = getCurrentCompanyId();
        apiServiceService.deleteService(id, companyId);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentCompanyId() {
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return user.companyId();
    }
}