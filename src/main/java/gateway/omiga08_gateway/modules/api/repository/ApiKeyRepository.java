package gateway.omiga08_gateway.modules.api.repository;


import gateway.omiga08_gateway.modules.api.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;


public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {
    Optional<ApiKey> findByKeyHash(String keyHash);
    List<ApiKey> findByApiServiceId(Long apiServiceId);
    List<ApiKey> findByApiService_Company_Id(Long companyId);
}