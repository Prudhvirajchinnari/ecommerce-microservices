package com.ecommerce.gateway;

import org.springframework.boot.autoconfigure.cache.CacheProperties;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10,20,1); //defaultrequestedtokens means only those no of tokens per req
    }

    @Bean
    public KeyResolver hostNameKeyResolver() {
        return exchange -> Mono.just(
                exchange.getRequest().getRemoteAddress().getHostName()); //like the localhost now or domain name if we have one for our app.
    }
// container for redis is running in the same path so that communication between redis and gateway happens because of above beans and pom dependency
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder){
        return builder.routes()
                .route("product-service", r -> r
                        .path("/api/products/**")
                        .filters(f -> f.retry(retryConfig -> retryConfig
                                        .setRetries(10) //for retry the setName is not there to apply the configs of gateway yml to here so we dont even have the configs of retry in the gateway yml in the first place.
                                        .setMethods(HttpMethod.GET) //that means retries only happen for get methods in the ProductController
                                ) //above retry is there first so circuitBreaker wont be reached, and the retry mechanism is best when the service is throwing an error or exception like the product when the url is "http://localhost:8080/api/products/simulate?fail=true" but if the service is unavailable then circuitbreaking is the better option to avoid retries latency.
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(hostNameKeyResolver()))
                                .circuitBreaker(config -> config
                                .setName("ecomBreaker") //fetching configs from gateway yml
                                .setFallbackUri("forward:/fallback/products")))   //we are not using circuitbreaker annotation here because we are setting the fallback at the gateway routing level with a reactor circuit breaker dependency in pom so we route configurations directly and forwards to FallbackController(http://localhost:8080//fallback/products).
//                        .filters(f -> f.rewritePath("/products(?<segment>/?.*)",
//                                "/api/products${segment}")) //if api is missing in the uri then we are prepending api
                        .uri("lb://PRODUCT"))
                .route("user-service", r -> r
                        .path("/api/users/**")
//                        .filters(f -> f.rewritePath("/users(?<segment>/?.*)",
//                                "/api/users${segment}"))
                        .uri("lb://user-service"))
                .route("order-service", r -> r
                        .path("/api/orders/**", "/api/cart/**")
//                        .filters(f -> f.rewritePath("/(?<segment>.*)",
//                                "/api/${segment}"))
                        .uri("lb://order"))
                .route("eureka-server", r -> r
                        .path("/eureka/main")
                        .filters(f -> f.rewritePath("/eureka/main", "/"))
                        .uri("http://localhost:8761"))
                .route("eureka-server-static", r -> r
                        .path("/eureka/**")
                        .uri("http://localhost:8761"))
                .build();

    }
}


//( ... ) — Creates a capturing group.
//
//?<segment> — Names that capturing group segment so you can inject its matched text into the replacement string using ${segment}.
//
// /? — Matches zero or one forward slash (/ is literal, ? means optional).
//
//.* — Matches zero or more of any character (., any character; *, zero or more times).

// we can have multiple gateways like 2 for the desktop and mobile users because maybe mobile users front end may not want complete data and we can trim the response in the gateway configuration itself which is serving the requests coming from the front-end of mobile
//we can also have an aggregator gateway type which will have an aggregator which will aggregate the responses of the microservices then pass that to the gateway to devices.