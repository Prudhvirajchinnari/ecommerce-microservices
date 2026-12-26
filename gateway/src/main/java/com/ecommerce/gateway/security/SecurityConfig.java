package com.ecommerce.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity //Your gateway project uses Spring Cloud Gateway, which is built on Spring WebFlux and Netty—not Tomcat.
//When you wrote @EnableWebSecurity and HttpSecurity in SecurityConfig.java, Spring tried to load its Servlet-based security filter (WebSecurityConfiguration), which expects Tomcat's jakarta.servlet.Filter class to exist. Because Netty doesn't use Servlets, that class simply isn't on the classpath—resulting in: NoClassDefFoundError: jakarta/servlet/Filter
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/api/products/**").hasRole("PRODUCT") //when the gateway is getting the request along with the token which is the last step of pkce flow, here spring will then be checking the role from the token after conversion/parsing done below along with request parse in the pathMatchers.
                        .pathMatchers("/api/orders/**").hasRole("ORDER")
                        .pathMatchers("/api/users/**").hasRole("USER")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor())))
                .build();
    }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {
        ReactiveJwtAuthenticationConverter jwtAuthenticationConverter = new ReactiveJwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<String> roles = jwt.getClaimAsMap("resource_access")
                    .entrySet().stream()
                    .filter(entry -> entry.getKey().equals("oauth2-pkce"))
                    .flatMap(entry -> ((Map<String, List<String>>) entry.getValue())
                            .get("roles").stream())
                    .toList();
            System.out.println("Extracted Roles: " + roles); //printing all the roles parsed
            return Flux.fromIterable(roles)
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role)); //FOR SPRING security to work with the roles in the above method in pathMatchers
        });
        return jwtAuthenticationConverter;
    } // for spring to parse the jwt and get the roles and authorize
}

//this is acting as a resourceserver because we don't build a request and pass, we take one from postman or front-end so no client-credentials flow is followed and not also the auth-code flow because auth-code flow is also just to confirm your identity with keycloak and enter the service