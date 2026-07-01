package gateway.omiga08_gateway.modules.api.repository;


import gateway.omiga08_gateway.modules.api.entity.TransformationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransformationRuleRepository extends JpaRepository<TransformationRule, Long> {
    List<TransformationRule> findByApiServiceIdAndActiveTrue(Long apiServiceId);
}