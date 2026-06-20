package ReliableCharge.ApiGateway.ApiRoute;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ReliableCharge.ApiGateway.Filter.JwtAuthenticationFilter;

@Configuration
public class ApiRoute {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiRoute.class);

    @Bean
    public RouteLocator gatewayRoutes(
            RouteLocatorBuilder builder,
            JwtAuthenticationFilter jwtFilter) {

        logger.info("========================================");
        logger.info("Loading API Gateway Routes");
        logger.info("Auth Service    -> http://localhost:8081");
        logger.info("User Service    -> http://localhost:8081");
        logger.info("Charger Service -> http://localhost:9090");
        logger.info("========================================");

        return builder.routes()

                // Public Routes
                .route("auth-service", r -> {
                    logger.info("Registering Route: auth-service");
                    return r.path("/api/auth/**")
                            .uri("http://localhost:8081");
                })

                // Protected User Routes
                .route("user-service", r -> {
                    logger.info("Registering Route: user-service");
                    return r.path("/api/users/**")
                            .filters(f -> f.filter(
                                    jwtFilter.apply(
                                            new JwtAuthenticationFilter.Config())))
                            .uri("http://localhost:8081");
                })

                // Protected Charger Routes
                .route("charger-service", r -> {
                    logger.info("Registering Route: charger-service");
                    return r.path("/api/chargers/**")
                            .filters(f -> f.filter(
                                    jwtFilter.apply(
                                            new JwtAuthenticationFilter.Config())))
                            .uri("http://localhost:9090");
                })

                .build();
    }
}