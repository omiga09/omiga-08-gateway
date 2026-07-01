package gateway.omiga08_gateway.modules.api.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

public interface RoutingService {
    ResponseEntity<String> route(String fullPath, HttpMethod method, HttpServletRequest request, String body);
}
