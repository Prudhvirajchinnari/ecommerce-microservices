package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.nio.channels.FileChannel;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> { //this repository is gonna deal with Product entity and a primary key of type Long
    List<Product> findByActiveTrue(); //List<Product> because that's what we gonna get from db. JPA is smart enough if we follow a particular syntax for the method then it will translate it automatically into the queries, find means select query By means condition

    //select p means we are gonna get all the column values of the records
    @Query("SELECT p FROM products p where p.active = true AND p.stockQuantity > 0 AND LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))") //to write our own query if we know that inbuilt methods of JPA can't fulfill. sql keywords like select, where can be in lowercase also. table name used is "products" because that's what's the table name set in db from Product.java model and in the query if you use Product instead of products then you get this error: Could not resolve root entity 'Product' in the console
    //lower(p.name) means we are converting the records product name values in lower case then comparing using LIKE with LOWER(CONCAT('%', :keyword, '%')) means any sentence(with spaces also) or word with anything on the left or right but keyword is there and then converting into lower case before comparison and colon before keyword means we gonna pass that value later
    List<Product> searchProducts(@Param("keyword") String keyword); //to pass the passed in String keyword inside the query where keyword is there

    Optional<Product> findByIdAndActiveTrue(Long id);
}
