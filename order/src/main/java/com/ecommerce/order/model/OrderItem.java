package com.ecommerce.order.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @ManyToOne // no cascade because we don't want changes from orderItem of a user of his order cause changes to the products in our warehouse.
//    //because we can have multiple order items for a single product from an order of a user.
//    @JoinColumn(name = "product_id", nullable = false) //reference column inclusion is optional. any ways it will be the primary key called id in the product entity in either of the cases.
//    private Product product; //in db, in ORDER_ITEM table we'll have product_id column only but if we are returning this order item as a response anywhere to outside then the complete product json will also be included inside the response json

    private String productId;

    private Integer quantity;
    private BigDecimal price;

    @ManyToOne // we can have multiple order items for a single order so, multiple order item records can be linked to one record of order.
    @JoinColumn(name = "order_id", nullable = false)
    private Order order; //link to the order to know to which order does this order item belongs to.

// need not to link order item again to user because it is already linked to order which in turn is linked to a user.
}
