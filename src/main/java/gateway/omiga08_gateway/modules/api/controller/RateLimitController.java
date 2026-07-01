package gateway.omiga08_gateway.modules.api.controller;


import gateway.omiga08_gateway.common.security.AuthenticatedUser;
import gateway.omiga08_gateway.modules.api.dto.CreateRateLimitRequestDto;
import gateway.omiga08_gateway.modules.api.dto.RateLimitResponseDto;
import gateway.omiga08_gateway.modules.api.service.RateLimitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/rate-limits")
public class RateLimitController {

    private final RateLimitService rateLimitService;

    public RateLimitController(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @PostMapping
    public ResponseEntity<RateLimitResponseDto> createOrUpdate(
            @Valid @RequestBody CreateRateLimitRequestDto request) {
        Long companyId = getCurrentCompanyId();
        RateLimitResponseDto response = rateLimitService.createOrUpdate(companyId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RateLimitResponseDto>> listAll() {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(rateLimitService.listForCompany(companyId));
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<RateLimitResponseDto> toggleActive(@PathVariable Long id) {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(rateLimitService.toggleActive(id, companyId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Long companyId = getCurrentCompanyId();
        rateLimitService.delete(id, companyId);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentCompanyId() {
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return user.companyId();
    }
}