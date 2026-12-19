package tn.unishop.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder,
                           @Value("${catalogue.url:http://localhost:9001}") String catalogueUrl,
@Value("${commande.url:http://localhost:9002}") String commandeUrl) {
        return builder.routes()
                .route("catalogue-service", r -> r.path("/api/produits/**").uri(catalogueUrl))
                .route("commande-service", r -> r.path("/api/commandes/**").uri(commandeUrl))
                .build();
    }
}