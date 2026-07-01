package gateway.omiga08_gateway.modules.api.controller;

import gateway.omiga08_gateway.common.security.AuthenticatedUser;
import gateway.omiga08_gateway.modules.api.dto.CreateFieldTransformationRequestDto;
import gateway.omiga08_gateway.modules.api.dto.CreateTransformationRuleRequestDto;
import gateway.omiga08_gateway.modules.api.dto.HeaderRuleResponseDto;
import gateway.omiga08_gateway.modules.api.entity.FieldTransformationRule;
import gateway.omiga08_gateway.modules.api.entity.TransformationRule;
import gateway.omiga08_gateway.modules.api.repository.ApiServiceRepository;
import gateway.omiga08_gateway.modules.api.repository.FieldTransformationRuleRepository;
import gateway.omiga08_gateway.modules.api.repository.TransformationRuleRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

    @RestController
    @RequestMapping("/api/transformations")
    @AllArgsConstructor
    public class TransformationController {

        private final TransformationRuleRepository transformationRuleRepository;
        private final FieldTransformationRuleRepository fieldTransformationRuleRepository;
        private final ApiServiceRepository apiServiceRepository;


        @PostMapping
        public ResponseEntity<HeaderRuleResponseDto> createRule(
                @Valid @RequestBody CreateTransformationRuleRequestDto request) {
            Long companyId = getCurrentCompanyId();
            var apiService = apiServiceRepository
                    .findByIdAndCompanyId(request.getApiServiceId(), companyId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "API service not found or you don't have access to it"));
            TransformationRule rule = TransformationRule.builder()
                    .apiService(apiService)
                    .type(request.getType())
                    .headerName(request.getHeaderName())
                    .headerValue(request.getHeaderValue())
                    .build();
            TransformationRule saved = transformationRuleRepository.save(rule);
            return ResponseEntity.status(HttpStatus.CREATED).body(toHeaderDto(saved));
        }

        @GetMapping("/service/{apiServiceId}")
        public ResponseEntity<List<HeaderRuleResponseDto>> getRulesForService(
                @PathVariable Long apiServiceId) {
            List<HeaderRuleResponseDto> rules = transformationRuleRepository
                    .findByApiServiceIdAndActiveTrue(apiServiceId).stream()
                    .map(this::toHeaderDto)
                    .toList();
            return ResponseEntity.ok(rules);
        }

        private HeaderRuleResponseDto toHeaderDto(TransformationRule rule) {
            return HeaderRuleResponseDto.builder()
                    .id(rule.getId())
                    .type(rule.getType().name())
                    .headerName(rule.getHeaderName())
                    .headerValue(rule.getHeaderValue())
                    .active(rule.isActive())
                    .build();
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteHeaderRule(@PathVariable Long id) {
            transformationRuleRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }


        @PostMapping("/fields")
        public ResponseEntity<FieldTransformationRule> createFieldRule(
                @Valid @RequestBody CreateFieldTransformationRequestDto request) {
            Long companyId = getCurrentCompanyId();

            var apiService = apiServiceRepository
                    .findByIdAndCompanyId(request.getApiServiceId(), companyId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "API service not found or you don't have access to it"));

            FieldTransformationRule rule = FieldTransformationRule.builder()
                    .apiService(apiService)
                    .sourceFieldName(request.getSourceFieldName())
                    .targetFieldName(request.getTargetFieldName())
                    .applyToRequest(request.isApplyToRequest())
                    .applyToResponse(request.isApplyToResponse())
                    .build();

            FieldTransformationRule saved = fieldTransformationRuleRepository.save(rule);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }

        @GetMapping("/fields/service/{apiServiceId}")
        public ResponseEntity<List<FieldTransformationRule>> getFieldRulesForService(
                @PathVariable Long apiServiceId) {
            return ResponseEntity.ok(
                    fieldTransformationRuleRepository.findByApiServiceIdAndActiveTrue(apiServiceId));
        }

        @DeleteMapping("/fields/{id}")
        public ResponseEntity<Void> deleteFieldRule(@PathVariable Long id) {
            fieldTransformationRuleRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }


        private Long getCurrentCompanyId() {
            AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            return user.companyId();
        }
    }
