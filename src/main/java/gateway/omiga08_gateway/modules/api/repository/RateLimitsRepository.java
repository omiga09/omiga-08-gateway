package gateway.omiga08_gateway.modules.api.repository;


import gateway.omiga08_gateway.modules.api.entity.RateLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;


public interface RateLimitsRepository extends JpaRepository<RateLimit, Long> {
    Optional<RateLimit> findByApiServiceId(Long apiServiceId);
    List<RateLimit> findByApiService_Company_Id(Long companyId);
}
