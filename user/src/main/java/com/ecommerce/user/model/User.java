package com.ecommerce.user.model;

//import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

//for post and put request setters from @Data are called inbuiltly

@Data   //getters and setters are provided by this annotation as the lombok dependency is used in pom
@Document(collection = "ecom_user")
public class User{
    @Id
    private String id;  //in mongodb id has to be in string and auto generation is not done and Automatically populated on save() if null!
    private String keycloakId; //user id in keycloak
    private String firstName;
    private String lastName;

    @Indexed(unique = true)  //in mongodb, if we want to filter the user by his/her mail
    private String email;
    private String phone;
    private UserRole role = UserRole.CUSTOMER; //UserRole is an Enum not a class to have it injected here
    private Address address; // the address and its fields itself will automatically comes here without an address id join column

    @CreatedDate
    //timestamp is created and kept inside createdAt when the user entry instance is inserted in the db for the first time.
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;

    //join operation with address is also not required for mongodb because it is a document store or no-sql db
}
