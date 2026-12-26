package com.ecommerce.order.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.Optional;

@Configuration
public class ProductServiceClientConfig {

//    @Bean
//    @Primary //so in general the spring uses the below bean to talk to eureka and there is also no possibility for us to specify the qualifier when spring 4+ wants to use this kind of a bean so we primary otherwise if somewhere in our code only we are gonna make use of this below bean and not the spring then we should use qualifier there if the primary is not here.
//    public RestClient.Builder defaultRestClientBuilder() {
//        return RestClient.builder();
//    }
//
//    @Bean
//    @LoadBalanced
//    public RestClient.Builder loadBalancedRestClientBuilder(){  //this will override the default restclient used by spring 4.0 above versions so above default one is written for spring to talk to eureka
//        return RestClient.builder();
//    }

    @Bean
    public ProductServiceClient restClientHttpInterface(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder restClientBuilder){ //in the baseurl below, product name is used instead of address so load balanced bean will be injected here with the help of qualifier.
        RestClient restClient = restClientBuilder
                .baseUrl("http://product")
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, ((request, response) -> Optional.empty()))  //if we get any error with status code starting with 4 then return empty json to cartservice addtocart.
                .build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                                            .builderFor(adapter)
                                            .build();
        return factory.createClient(ProductServiceClient.class);
    }
}
