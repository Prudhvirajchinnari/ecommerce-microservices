package com.ecommerce.user.model;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data //for getters and setters along with requiredargs constructor
public class Address {
    private long id;

    private String street;
    private String city;
    private String state;
    private String country;
    private String zipcode;

}
