package gateway.omiga08_gateway.modules.api.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;


@Entity
@Table(name = "field_transformation_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldTransformationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_service_id", nullable = false)
    private ApiService apiService;

    @Column(nullable = false)
    private String sourceFieldName;

    @Column(nullable = false)
    private String targetFieldName;

    @Column(nullable = false)
    private boolean applyToRequest;

    @Column(nullable = false)
    private boolean applyToResponse;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.active = true;
    }
}