package com.ecommerce.order.clients;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Autowired(required = false)  //that means if the dependency is not found then the application won't crash
    private ObservationRegistry observationRegistry;

    @Autowired(required = false)
    private Tracer tracer;

    @Autowired(required = false)
    private Propagator propagator;

    @Bean
    @Primary
    //so in general the spring uses the below bean to talk to eureka and there is also no possibility for us to specify the qualifier when spring 4+ wants to use this kind of a bean so we primary otherwise if somewhere in our code only we are gonna make use of this below bean and not the spring then we should use qualifier there if the primary is not here.
    public RestClient.Builder defaultRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder(){  //this will override the default restclient used by spring 4.0 above versions so above default one is written for spring to talk to eureka
        RestClient.Builder builder = RestClient.builder();

        if(observationRegistry  != null){
            builder.requestInterceptor(createTracingInterceptor());
        }
        return builder;
    }

    private ClientHttpRequestInterceptor createTracingInterceptor() {
        return ((request, body, execution) -> {
            if(tracer != null && propagator != null
                    && tracer.currentSpan() != null){
                propagator.inject(tracer.currentTraceContext().context(),
                        request.getHeaders(),
                        (carrier, key, value) -> carrier.add(key, value));
            }
            return execution.execute(request, body); //anonymous class impl so return to be there based on the return type of the method signature declared in the functional interface.
        });
    }
}
