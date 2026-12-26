package com.ecommerce.user.model;

public enum UserRole {
    CUSTOMER, ADMIN //everything inside an enum is considered to be an object
//    the entity user have the role as cutomer but in the database, the role column for that record shows as 0 and 1 for admin role if kept in user entity. In postman, we are not passing the UserRole in the json
}
