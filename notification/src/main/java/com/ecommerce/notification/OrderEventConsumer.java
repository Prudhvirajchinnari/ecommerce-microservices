package com.ecommerce.notification;

import com.ecommerce.notification.payload.OrderCreatedEvent;
import com.ecommerce.notification.payload.OrderStatus;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Consumer;

@Service
@Slf4j
public class OrderEventConsumer {

//    @RabbitListener(queues = "${rabbitmq.queue.name}") //subscription to the queue
////    public void handleOrderEvent(Map<String, Object> orderEvent) {// we definitely know that the type of key is String but the value can be int or String so used Object here so that if it is int that is coming from a pair then it will be type converted to Integer and received and if the value of a pair is a String then that will be received with type as Object as Strings are also Objects
//    public void handleOrderEvent(OrderCreatedEvent orderEvent) { //the above rabbitlistener annotation lets us have this event object injected in the parameter place from the queue.
//        System.out.println("Received order Event " + orderEvent);
//
//        long orderId = orderEvent.getOrderId();
//        OrderStatus orderStatus = orderEvent.getStatus(); //from Object to String because orderStatus is with a strict type as String and not the ancestor type as Object
//
//        System.out.println("Order Id: " + orderId);
//        System.out.println("Order Status: " + orderStatus);
//
//        //Update database
//        //Send Notification
//        //Send Emails
//        //Generate Invoice
//        //Send Seller Notification
//    }

    @Bean
    public Consumer<OrderCreatedEvent> orderCreatedEventConsumer() {
        return event -> {
            log.info("Received order created event for order: {}", event.getOrderId());
            log.info("Received order created event for user: {}", event.getUserId());
        };
    }
}
//}

// I wrote notification service after shutting all the apps and even the docker rabbit mq container and wrote this the next day and restarted all the containers and services but still, the previous day order messages are still in the queue and are consumed because I got a console output as: Received order Event {orderId=7, status=CREATED}
//Received order Event {orderId=8, status=CREATED}
