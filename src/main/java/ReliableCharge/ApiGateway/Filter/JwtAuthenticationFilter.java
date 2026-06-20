package ReliableCharge.ApiGateway.Filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class JwtAuthenticationFilter
        extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final WebClient.Builder webClientBuilder;

    public JwtAuthenticationFilter(WebClient.Builder webClientBuilder) {
        super(Config.class);
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public GatewayFilter apply(Config config) {

        return (exchange, chain) -> {

            String path = exchange.getRequest().getURI().getPath();
            String method = exchange.getRequest().getMethod().name();

            logger.info("Incoming Request => {} {}", method, path);

            String authHeader = exchange.getRequest()
                    .getHeaders()
                    .getFirst("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {

                logger.warn(
                        "Authorization header missing or invalid for path: {}",
                        path);

                exchange.getResponse()
                        .setStatusCode(HttpStatus.UNAUTHORIZED);

                return exchange.getResponse().setComplete();
            }

            logger.debug("JWT token found. Validating...");

            return webClientBuilder.build()
                    .post()
                    .uri("http://localhost:8081/api/auth/validate")
                    .header("Authorization", authHeader)
                    .retrieve()
                    .toBodilessEntity()
                    .flatMap(response -> {

                        logger.info(
                                "JWT validated successfully. Forwarding request to downstream service. Path={}",
                                path);

                        return chain.filter(exchange);
                    })
                    .onErrorResume(ex -> {

                        logger.error(
                                "JWT validation failed for path {}. Error: {}",
                                path,
                                ex.getMessage());

                        exchange.getResponse()
                                .setStatusCode(HttpStatus.UNAUTHORIZED);

                        return exchange.getResponse().setComplete();
                    });
        };
    }

    public static class Config {
    }
}