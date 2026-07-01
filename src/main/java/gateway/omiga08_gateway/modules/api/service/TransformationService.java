package gateway.omiga08_gateway.modules.api.service;

import com.fasterxml.jackson.core.type.TypeReference;
import gateway.omiga08_gateway.enums.TransformationType;
import gateway.omiga08_gateway.modules.api.entity.FieldTransformationRule;
import gateway.omiga08_gateway.modules.api.entity.TransformationRule;
import gateway.omiga08_gateway.modules.api.repository.FieldTransformationRuleRepository;
import gateway.omiga08_gateway.modules.api.repository.TransformationRuleRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class TransformationService {

    private final TransformationRuleRepository transformationRuleRepository;
    private final FieldTransformationRuleRepository fieldTransformationRuleRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();


    // --- HEADER TRANSFORMATIONS ---
    public void applyRequestTransformations(Long apiServiceId, HttpHeaders headers) {
        List<TransformationRule> rules =
                transformationRuleRepository.findByApiServiceIdAndActiveTrue(apiServiceId);

        for (TransformationRule rule : rules) {
            if (rule.getType() == TransformationType.ADD_REQUEST_HEADER) {
                headers.set(rule.getHeaderName(), rule.getHeaderValue());
            } else if (rule.getType() == TransformationType.REMOVE_REQUEST_HEADER) {
                headers.remove(rule.getHeaderName());
            }
        }
    }

    public void applyResponseTransformations(Long apiServiceId, HttpHeaders headers) {
        List<TransformationRule> rules =
                transformationRuleRepository.findByApiServiceIdAndActiveTrue(apiServiceId);

        for (TransformationRule rule : rules) {
            if (rule.getType() == TransformationType.ADD_RESPONSE_HEADER) {
                headers.set(rule.getHeaderName(), rule.getHeaderValue());
            } else if (rule.getType() == TransformationType.REMOVE_RESPONSE_HEADER) {
                headers.remove(rule.getHeaderName());
            }
        }
    }

    // --- FIELD TRANSFORMATIONS---
    public String transformRequestBody(Long apiServiceId, String body) {
        return transformBody(apiServiceId, body, true);
    }

    public String transformResponseBody(Long apiServiceId, String body) {
        return transformBody(apiServiceId, body, false);
    }

    private String transformBody(Long apiServiceId, String body, boolean isRequest) {

        if (body == null || body.isBlank()) {
            return body;
        }

        List<FieldTransformationRule> rules =
                fieldTransformationRuleRepository.findByApiServiceIdAndActiveTrue(apiServiceId);

        List<FieldTransformationRule> applicableRules = rules.stream()
                .filter(r -> isRequest ? r.isApplyToRequest() : r.isApplyToResponse())
                .toList();

        if (applicableRules.isEmpty()) {
            return body;
        }

        try {
            Map<String, Object> jsonMap = objectMapper.readValue(
                    body, new TypeReference<LinkedHashMap<String, Object>>() {});

            for (FieldTransformationRule rule : applicableRules) {
                if (jsonMap.containsKey(rule.getSourceFieldName())) {
                    Object value = jsonMap.remove(rule.getSourceFieldName());
                    jsonMap.put(rule.getTargetFieldName(), value);
                }
            }

            return objectMapper.writeValueAsString(jsonMap);

        } catch (Exception e) {
            log.warn("Failed to transform body fields, returning original body. Error: {}",
                    e.getMessage());
            return body;
        }
    }
}