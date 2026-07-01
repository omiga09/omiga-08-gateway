package gateway.omiga08_gateway.modules.api.repository;

import gateway.omiga08_gateway.modules.api.entity.ApiServiceInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApiServiceInstanceRepository extends JpaRepository<ApiServiceInstance, Long> {
    List<ApiServiceInstance> findByApiServiceIdAndActiveTrueAndHealthyTrue(Long apiServiceId);
}