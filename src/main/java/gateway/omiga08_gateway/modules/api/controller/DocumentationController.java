package gateway.omiga08_gateway.modules.api.controller;


import gateway.omiga08_gateway.common.security.AuthenticatedUser;
import gateway.omiga08_gateway.modules.api.dto.ApiDocumentationDto;
import gateway.omiga08_gateway.modules.api.service.ApiServiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
@RequestMapping("/api/documentation")
public class DocumentationController {

    private final ApiServiceService apiServiceService;

    public DocumentationController(ApiServiceService apiServiceService) {
        this.apiServiceService = apiServiceService;
    }

    @GetMapping
    public ResponseEntity<List<ApiDocumentationDto>> getDocumentation() {
        Long companyId = getCurrentCompanyId();
        return ResponseEntity.ok(apiServiceService.getPublicDocumentation(companyId));
    }

    private Long getCurrentCompanyId() {
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return user.companyId();
    }
}