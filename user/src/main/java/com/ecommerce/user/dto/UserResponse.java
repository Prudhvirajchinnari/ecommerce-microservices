package com.ecommerce.user.dto;

import com.ecommerce.user.model.UserRole;
import lombok.Data;

@Data
public class UserResponse {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private UserRole role;
    private AddressDto address;
}
//this is a DTO means data transfer object which helps in a design pattern where the data is transferred among the software application sub-systems
//so we can have control over what data to take and what data to showcase to the application that hits our end-point, simply in post-man we get to only see these above values in the json object and not all the User entity variable values as a json object if we are converting the User to UserResponse inside UserService before returning to the controller