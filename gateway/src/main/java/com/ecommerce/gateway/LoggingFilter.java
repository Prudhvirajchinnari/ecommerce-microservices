package com.ecommerce.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

//@Component //so this class itself will become a bean at startup and ready to be injected and this class can also have @Bean methods which will return the beans that are going to be injected at places like we see in the @Configuration class but if one bean method is calling another bean method then due to the absence of CGLIB proxy unlike in configuration, a new object of the called method return type gets created and calling happens instead of making use of singleton bean that is already managed by the container.
public class LoggingFilter implements GlobalFilter {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        logger.info("Incoming request to: {}", exchange.getRequest().getPath());
        return chain.filter(exchange);
    }
}



//Think of GlobalFilter as the boundary translator and policy enforcer sitting between the outside caller (Postman/frontend) and your internal microservices (user-service, product, order). Every time the Gateway proxies a request to an internal service, GlobalFilter lets you standardize what enters and leaves your internal network.
//What GlobalFilter Does for Internal Service Communication
//Translating External Auth into Internal Identity: After validating an external JWT token at the Gateway, a GlobalFilter can extract the userId or roles from the token and inject clean internal headers (such as X-User-Id or X-Internal-Gateway: true) into the outgoing request so order and user-service know who the caller is without re-parsing the JWT.
//Stripping Untrusted External Headers: It can remove sensitive or spoofable headers (such as browser Cookie headers or client-supplied X-User-Id headers) before the request reaches your internal microservices.
//Propagating Correlation & Tracing Context: It ensures every internal hop carries consistent request/correlation IDs so logs across Gateway, order, product, and user-service tie together cleanly.
//Inspecting Post-Routing & Load-Balanced Responses: Because it runs inside the Gateway routing chain, it can see which internal instance handled the call (8082 vs 8085), measure internal response times, and standardize error responses before sending them back to the client.
//What GlobalFilter Does Not Cover
//Direct Service-to-Service Calls (order → product): When order calls product directly using its @LoadBalanced RestClient, that traffic stays inside your internal network and does not pass through the Gateway—so GlobalFilter does not run on those internal calls. (That is why you used ClientHttpRequestInterceptor on RestClient earlier for service-to-service header propagation in restclientconfig of client in order.)