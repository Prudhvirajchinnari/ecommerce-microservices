package com.ecommerce.user.repository;

import com.ecommerce.user.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<User, String> {//we are given access to the methods for this user entity type and also this primary key type so findAll gets us list of users in userService because we mentioned User entity type here
}
