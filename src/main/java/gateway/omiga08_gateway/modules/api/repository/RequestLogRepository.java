package gateway.omiga08_gateway.modules.api.repository;


import gateway.omiga08_gateway.modules.api.entity.RequestLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

public interface RequestLogRepository extends JpaRepository<RequestLog, Long> {

    Page<RequestLog> findByCompanyIdOrderByTimestampDesc(Long companyId, Pageable pageable);
    Page<RequestLog> findByCompanyIdAndApiServiceIdOrderByTimestampDesc(
            Long companyId, Long apiServiceId, Pageable pageable);
    long countByCompanyIdAndTimestampBetween(
            Long companyId, Instant start, Instant end);
    long countByCompanyIdAndStatusCodeGreaterThanEqualAndTimestampBetween(
            Long companyId, int statusCode, Instant start, Instant end);
}