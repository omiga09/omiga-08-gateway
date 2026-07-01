package gateway.omiga08_gateway.modules.api.repository;


import gateway.omiga08_gateway.modules.api.entity.FieldTransformationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FieldTransformationRuleRepository extends JpaRepository<FieldTransformationRule, Long> {
    List<FieldTransformationRule> findByApiServiceIdAndActiveTrue(Long apiServiceId);
}