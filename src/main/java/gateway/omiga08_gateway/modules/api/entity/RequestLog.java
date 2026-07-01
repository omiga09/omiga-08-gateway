package gateway.omiga08_gateway.modules.api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;


@Entity
@Table(name = "request_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String requestId;

    private Long companyId;

    private Long apiServiceId;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false, length = 500)
    private String path;

    private Integer statusCode;

    private Long responseTimeMs;

    private String sourceIp;

    @Column(length = 1000)
    private String errorMessage;

    @Column(nullable = false)
    private Instant timestamp;
}