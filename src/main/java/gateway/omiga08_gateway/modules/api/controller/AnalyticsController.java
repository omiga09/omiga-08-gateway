package gateway.omiga08_gateway.modules.api.controller;


import gateway.omiga08_gateway.common.security.AuthenticatedUser;
import gateway.omiga08_gateway.modules.api.dto.AnalyticsSummaryDto;
import gateway.omiga08_gateway.modules.api.dto.RequestLogResponseDto;
import gateway.omiga08_gateway.modules.api.service.RequestLogService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@AllArgsConstructor
public class AnalyticsController {

    private final RequestLogService requestLogService;

    @GetMapping("/logs")
    public ResponseEntity<Page<RequestLogResponseDto>> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(requestLogService.getLogsForCompany(companyId, page, size));
    }

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getSummary(
            @RequestParam(defaultValue = "24") int hours) {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(requestLogService.getSummary(companyId, hours));
    }

    private Long getCurrentCompanyId() {
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return user.companyId();
    }
}