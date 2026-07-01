package gateway.omiga08_gateway.modules.api.entity;


import gateway.omiga08_gateway.enums.Visibility;
import gateway.omiga08_gateway.modules.company.entity.Company;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;


@Entity
@Table(name = "api_services")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false, unique = true)
    private String basePath;

    @Column(nullable = false)
    private String backendUrl;

    private String description;

    @Column(nullable = false)
    private String allowedMethods;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Visibility visibility;

    private String healthCheckUrl;

    @Column(nullable = false)
    private int connectTimeoutMs;

    @Column(nullable = false)
    private int readTimeoutMs;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.active = true;
        if (this.visibility == null) {
            this.visibility = Visibility.PRIVATE;
        }
        if (this.connectTimeoutMs == 0) {
            this.connectTimeoutMs = 5000;
        }
        if (this.readTimeoutMs == 0) {
            this.readTimeoutMs = 10000;
        }
        if (this.version == null) {
            this.version = "v1";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}