package gateway.omiga08_gateway.modules.api.repository;

import gateway.omiga08_gateway.modules.api.entity.ApiService;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApiServiceRepository extends JpaRepository<ApiService, Long> {
    List<ApiService> findByCompanyId(Long companyId);
    Optional<ApiService> findByBasePath(String basePath);
    boolean existsByBasePath(String basePath);
    Optional<ApiService> findByIdAndCompanyId(Long id, Long companyId);
}