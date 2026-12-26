package com.ecommerce.order.repository;

import com.ecommerce.order.model.CartItem;
//import com.app.ecom.model.Product;
//import com.app.ecom.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    CartItem findByUserIdAndProductId(String userId, String productId); //will be translated to query by JPA

    void deleteByUserIdAndProductId(String userId, String productId);

    List<CartItem> findByUserId(String userId);

//    List<CartItem> findByUser(String user);
    void deleteByUserId(String userId);
}
