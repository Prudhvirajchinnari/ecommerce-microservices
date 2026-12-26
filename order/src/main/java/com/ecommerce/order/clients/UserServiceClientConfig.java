package com.ecommerce.order.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.Optional;

@Configuration
public class UserServiceClientConfig {

    //here primary bean is not required again.
//    @Bean
//    @LoadBalanced
//    public RestClient.Builder loadBalancedUserRestClientBuilder(){
//        return RestClient.builder();
//    }

    //method names should not be same as other methods and also any class
    @Bean
    public UserServiceClient restClientUserHttpInterface(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder restClientBuilder){ //qualifier is required here also, as we have 3 beans of type RestClient.Builder -> the default one, one inside ProductServiceClientConfig and this
        RestClient restClient = restClientBuilder
                .baseUrl("http://user-service")
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, ((request, response) -> Optional.empty()))  //if we get any error with status code starting with 4 then return empty json to cartservice addtocart.
                .build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(adapter)
                .build();
        return factory.createClient(UserServiceClient.class);
    }
}
