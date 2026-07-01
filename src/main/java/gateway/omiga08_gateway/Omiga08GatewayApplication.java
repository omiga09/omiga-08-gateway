package gateway.omiga08_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class Omiga08GatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(Omiga08GatewayApplication.class, args);
	}
}
