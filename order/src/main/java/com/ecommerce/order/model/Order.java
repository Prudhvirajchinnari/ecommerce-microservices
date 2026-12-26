package com.ecommerce.order.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "orders") //because order is a reserved keyword to be a table name
@Data
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @ManyToOne //multiple orders can be placed by a single user
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;

    private String userId;

    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING) //we used an enum below and this annotation is not needed i guess
    private OrderStatus status =  OrderStatus.PENDING;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true) //one order can have multiple order items that's why we are using List below. and cascade is used because the changes done in Order should be reflected at order item as well and orphan removal is that if an order got removed then order items linked to that order should also be removed from db.
    //mappedBy is not needed but without that the hibernated will create an additional table for the linking process and the functionality won't be disturbed but using mappedBy, the db stays clean and basically here List<OrderItem> is used and mappedBy indicates that this below field need not to be linked again as OrderItem already linked using (private Order "order") with Order.
    private List<OrderItem> items = new ArrayList<>(); // initial declaration if there are no order items linked to order id.

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
