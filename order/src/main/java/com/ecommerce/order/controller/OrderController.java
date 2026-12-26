package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader("X-User-ID") String userId){
        return orderService.createOrder(userId)
                .map(orderResponse -> new ResponseEntity<>(orderResponse, HttpStatus.CREATED))
                //OrderResponse type is need not be mentioned again in <> of ResponseEntity, because we are passing the orderResponse of type OrderResponse only but if we used new ResponseEntity<OrderResponse>("orderService.createOrder(userId)", HttpStatus.CREATED); then OrderResponse need to be there in <>.
                .orElseGet(() -> ResponseEntity.badRequest().build()); // we get Optional type so we need orElse block
    }
}
