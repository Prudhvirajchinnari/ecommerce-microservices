package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderCreatedEvent;
import com.ecommerce.order.dto.OrderItemDTO;
import com.ecommerce.order.dto.OrderResponse;
//import com.app.ecom.model.*;
import com.ecommerce.order.repository.OrderRepository;
//import com.app.ecom.repository.UserRepository;
import com.ecommerce.order.model.OrderStatus;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import lombok.RequiredArgsConstructor;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartService cartService;
//    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
//    private final RabbitTemplate rabbitTemplate;
    private final StreamBridge streamBridge;

//    @Value("${rabbitmq.exchange.name}")
//    private String exchangeName;
//
//    @Value("${rabbitmq.routing.key}")
//    private String routingKey;

    public Optional<OrderResponse> createOrder(String userId) {
        //Validate for cart items
        List<CartItem> cartItems = cartService.getCart(userId);
        if(cartItems.isEmpty()) {
            return Optional.empty();
        }
        //Validate for user

//        Optional<User> userOptional = userRepository.findById(Long.valueOf(userId));
//        if(userOptional.isEmpty()) {
//            Optional.empty();
//        }
//        User user = userOptional.get();
        //Calculate total price
        //stream can only be used with lists
        BigDecimal totalPrice = cartItems.stream()
                .map(CartItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add); //means initially it is zero then we keep on adding the prices and put in totalPrice at once.

        //Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setTotalAmount(totalPrice);
        List<OrderItem> orderItems = cartItems.stream()
                .map(item -> new OrderItem( // for every cart item we are creating an OrderItem, think of this as a basic app where user must add items to cart to place an order not like we see that in flipkart or amazon where we can directly buy from product page maybe we can do that also by directing the buy option click to cart creation for that single product and then...
                        null, //because id needs to be auto generated for an order item
                        item.getProductId(),
                        item.getQuantity(),
                        item.getPrice(),
                        order  //passing all the fields while creating the object for OrderItem only because we have AllArgsConstructor in OrderItem and OrderItem has order object in its model.
                ))
                .toList(); //or .collect(Collectors.toList());
        order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order); // that's the reason why we have cascade in order for order items so that when you save the order with List of order items then all those OrderItems will also get created.

        //Clear the cart
        cartService.clearCart(userId);

        //Public order created event
        OrderCreatedEvent event = new OrderCreatedEvent(   //you are creating your own object so why would we need injection
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getStatus(),

                savedOrder.getTotalAmount(),
                mapToOrderItemDTOs(savedOrder.getItems()),  //must match the order in which the constructor in OrderCreatedEvent is accepting
                savedOrder.getCreatedAt()
        );
//        rabbitTemplate.convertAndSend(exchangeName,
//                routingKey,
//                event);
        streamBridge.send("createOrder-out-0", event);  //we can use Message Builder with functions concept to send the message but this is preferable and common. because supplier function and all inside kafka project is for learning purpose as in the production grade applications, the messages are sent when an event is driven
// for sending message to even kafka is possible using streamBridge
        return Optional.of(mapToOrderResponse(savedOrder));
    }
    // for orderCreatedEvent we need orderItemDto
    private List<OrderItemDTO> mapToOrderItemDTOs(List<OrderItem> items) {
        return items.stream()
                .map(item -> new OrderItemDTO(
                        item.getId(),
                        item.getProductId(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice().multiply(new BigDecimal(item.getQuantity()))
                )).collect(Collectors.toList());
    }

    private OrderResponse mapToOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getItems().stream()
                        .map(orderItem -> new OrderItemDTO(
                                orderItem.getId(),
                                orderItem.getProductId(),
                                orderItem.getQuantity(),
                                orderItem.getPrice(),
                                orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()))
                        ))
                        .toList(), //stream is used so .collect(Collectors.toList()) or .toList() has to be used when returning
                order.getCreatedAt()
        );
    }
}
