package com.ecommerce.order.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor //without this constructor also the JPA seems to be working fine but if you had your custom constructor or AllArgsConstructor annotation used then hidden default constructor provided by Java will be gone so NoArgsConstructor annotation need to be used in that case for hibernate to work like to create reflection and mapping of records to entity objects and proxy creation
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

//    @ManyToOne // one user can add many cart items into his/her cart, here cascade and orphaneremoval are not required because User must have been already created so we are not creating User along with cartItem again during cartItem create operation and we dont want any operation performed on cart to be reflected in the User also and also in a way like if the cart become null then User gets removed -> no! so  there is no orphaneremoval as true here.
//    @JoinColumn(name = "user_id", nullable = false) //so we created a column with name user_id and the reference column is not required because in general it will link with the primary key in the User
//    private User user;
//
//    @ManyToOne
//    @JoinColumn(name = "product_id", nullable = false)
//    private Product product;

    private String userId;
    private String productId;

    private Integer quantity;
    private BigDecimal price;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
