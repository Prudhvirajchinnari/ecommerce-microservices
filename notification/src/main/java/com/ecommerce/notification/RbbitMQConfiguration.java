//package com.ecommerce.notification;
//
//import org.springframework.amqp.core.*;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.core.RabbitAdmin;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
//import org.springframework.amqp.support.converter.MessageConverter;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class RbbitMQConfiguration {
//
//    @Value("${rabbitmq.queue.name}")
//    private String queueName;
//
//    @Value("${rabbitmq.exchange.name}")
//    private String exchangeName;
//
//    @Value("${rabbitmq.routing.key}")
//    private String routingKey;
//
//
//    @Bean
//    public Queue queue() {
//        return QueueBuilder.durable(queueName).build();
//    }
//
//
//    @Bean
//    public TopicExchange exchange() {
//        return ExchangeBuilder.topicExchange(exchangeName)
//                .durable(true)
//                .build();
//    }
//
//    @Bean
//    public Binding binding() {
//        return BindingBuilder.bind(queue())
//                .to(exchange())
//                .with(routingKey);
//    }
//
////    admin bean is not required because that bean is already created in the order
//
//    @Bean
//    public MessageConverter messageConverter() {
//        return new JacksonJsonMessageConverter();
//    }
//
//    //rabbit template is also not required because we only receive in the notification service and not send anything.
//}
//// this class not required when working with spring cloud streams