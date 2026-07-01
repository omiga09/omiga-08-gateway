package gateway.omiga08_gateway.modules.api.service;


import gateway.omiga08_gateway.modules.api.entity.ApiServiceInstance;
import gateway.omiga08_gateway.modules.api.repository.ApiServiceInstanceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;


@Slf4j
@Service
public class LoadBalancerService {

    private final ApiServiceInstanceRepository instanceRepository;

    private final ConcurrentHashMap<Long, AtomicInteger> roundRobinCounters =
            new ConcurrentHashMap<>();

    public LoadBalancerService(ApiServiceInstanceRepository instanceRepository) {
        this.instanceRepository = instanceRepository;
    }

    public String selectBackendUrl(Long apiServiceId, String fallbackUrl) {

        List<ApiServiceInstance> instances = instanceRepository
                .findByApiServiceIdAndActiveTrueAndHealthyTrue(apiServiceId);

        if (instances.isEmpty()) {
            return fallbackUrl;
        }

        AtomicInteger counter = roundRobinCounters.computeIfAbsent(
                apiServiceId, k -> new AtomicInteger(0));

        int index = Math.abs(counter.getAndIncrement() % instances.size());
        ApiServiceInstance selected = instances.get(index);

        log.debug("Load balancer selected instance: {} for apiServiceId={}",
                selected.getBackendUrl(), apiServiceId);

        return selected.getBackendUrl();
    }
}