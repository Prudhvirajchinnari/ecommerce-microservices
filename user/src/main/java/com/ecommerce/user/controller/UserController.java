package com.ecommerce.user.controller;

import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor   //provides a default constructor in which injection are done for userService
@RequestMapping("/api/users") //base or common url for all the controller methods and depending on the kind of request like get, put, post, or delete and the url, the methods gets executed
@Slf4j //lombok annotation to inject the "log" automatically
public class UserController {

//    private static Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;  //can use autowired or requiredargsconstructor below restcontroller on top, it will demand spring boot to inject the bean for the final variable only

//    @GetMapping("/api/users")
//    @RequestMapping(value = "/api/users", method = RequestMethod.GET)
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return new ResponseEntity<>(userService.fetchAllUsers(),
                                    HttpStatus.OK); // we can use any http status code like NOT_FOUND even the data is returned, with response entity and httpstatus we have control over what status code to show in response
        //return ResponseEntity.ok(userService.fetchAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id){
//        User user = userService.fetchUser(id);
//        if(user == null) return ResponseEntity.notFound().build();  //build is used to build the body because we are not passing any body inside notFound like we do for ok
//        //if we did not put the notFound we will get 200 ok response only again even the response body dont have any user as we return null in UserService
//        return ResponseEntity.ok(user);

//        logger.info("Request received for user {}", id); //debug and trace logs wont be displayed in the console
        log.info("Request received for user {}", id);
        return userService.fetchUser(id)
                .map(ResponseEntity::ok) // if the user is
                // present with that id then it maps to that response entity
                //in user service we have optional user being returned hence we can make use of map and all which are inbuilt methods of optional java class
                .orElseGet(() -> ResponseEntity.notFound().build());  //otherwise we need to pass a supplier lambda exp inside orElseGet to send a not found response. orElseGet always expects a lamba exp as the parameter because the declared parameter it have is a functional interface and we can only give the body of that interface.
    }

    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody UserRequest userRequest){//mapping to userRequest if the json is having additional values then we gonna leave them
        userService.addUser(userRequest);
        return ResponseEntity.ok("User added successfully");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@RequestBody UserRequest updateUserRequest,
                                             @PathVariable String id){
        if(userService.updateUser(updateUserRequest, id)) return ResponseEntity.ok("User data updated successfully");
        return new ResponseEntity<>("couldn't find the user", HttpStatus.NOT_FOUND);
        //return ResponseEntity.notFound().build("can't find yaar"); - this is "wrong" because notFound or build doest take any arguments as <T> like the ok() does so the only way to show a message even during not found case is to create the object like above.
    }
}
