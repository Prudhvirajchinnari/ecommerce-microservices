package com.ecommerce.gateway;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

//@Component
//@Component is required because Spring only adds classes to its active request-handling pipeline if they are registered as Spring beans inside the Spring container (ApplicationContext).
//Without @Component (or a @Bean method in a @Configuration class), JwtAuthFilter is just an unused .java file sitting on your disk—Spring never creates an instance of it, so it never runs on incoming requests.
//Here is what happens behind the scenes when you add @Component:
//Component Scanning finds the class: At startup, @SpringBootApplication scans com.ecommerce.gateway for classes annotated with @Component (and @Service, @Repository, @Controller).
//Spring instantiates and registers it: Spring calls new JwtAuthFilter() automatically and stores that object in its container as a WebFilter bean.
//WebFlux wires all WebFilter beans into the pipeline: Spring Cloud Gateway's reactive web engine (FilteringWebHandler / WebHttpHandlerBuilder) asks the Spring container for every registered WebFilter bean and puts them in front of every incoming HTTP request.
public class JwtAuthFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String authHeader = exchange.getRequest()
                .getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete(); // we are not allowing the request to go forward and completing the response here itself after setting the status code.
        }

        //TODO: validate JWT token in terms of security

        return chain.filter(exchange);
    }
}


//Use WebFilter when you want to block or inspect traffic at the front door before routing happens (authentication gate, CORS, raw request logging, protecting /actuator/**).
//Use GlobalFilter when you want to transform or observe traffic being proxied to internal microservices (injecting X-User-Id, inspecting which Eureka instance lb:// picked, measuring downstream latency).