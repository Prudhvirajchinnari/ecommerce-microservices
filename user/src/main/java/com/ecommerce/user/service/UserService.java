package com.ecommerce.user.service;

import com.ecommerce.user.dto.AddressDto;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.model.Address;
import com.ecommerce.user.model.User;
import com.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository; //if we are using @requiredargsconstuctor then this have to be final only and not needed for autowired and for our manual parameterized constructor.
    private final KeyCloakAdminService keyCloakAdminService;
    //private List<User> userList = new ArrayList<>();
//    private Long nextId = 1L;

//    public UserService(UserRepository userRepository) {
//        this.userRepository = userRepository;  //as repository is declared with the annotation called @Repository and any class with any annotation like bean or anything(@service) will be managed by spring and store in its IOC
//        //so whenever spring needs to make use of UserService, spring would have already have an object created as userService with userRepository being the parameter because of this constructor. -> like new UserService(userRepository);, this pre creation of objects only helps spring to do the injection process whenever it wants.
//    }

    public List<UserResponse> fetchAllUsers(){

//        return userRepository.findAll(); // this method is an inbuilt method provided by JPA and it only returns the entire record data mapping to User and can't map to UserResponse
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)// "::": Tells Java: "Don't execute this method right now. Just hand over a reference to this method so the Stream can invoke it on every single element. and "this" -> refers to the current object called UserService and once also check the updateUser where we wrote like "existingUser ->" so there the existingUser is of type User which is taken as an element from the stream.
                //or .map(user -> this.mapToUserResponse(user)) and going beyond this statement gets us UserResponse.
                .collect(Collectors.toList()); // or we can also do like we put response of findAll in userList in which users are there and run a for each loop for every user inside userlist and add the response of maptouserresponse(user) to the userResponseList in which only the userResponse objects are present
    }//.map, .collect, ... are not just linked to only streams we can use anywhere.

    public void addUser(UserRequest userRequest){
        //user.setId(nextId++);
        // to add the user in keycloak before adding in the db.
        String token = keyCloakAdminService.getAdminAccessToken();
        String keycloakUserId = keyCloakAdminService.createUser(token, userRequest);

        User u = new User();  //u object is created here and passed below so return type of UpdateUserFromRequest can stay as void as the object is same inside the UpdateUserFromRequest also, but just we get a new reference to the same object inside UpdateUserFromRequest thats all. so the object being modified inside that method is the same.
        //you created user object that means role gets assigned and also the id gets auto generated in user and userRequest dont have those because we dont expect a person to give us those, PROBLEM: if we dont have userRequest dto then post request could work as update if the id is also passed in the json like lets say we already have a user record with id 1(auto-generated) but next time a person did a post request along with id as 1 in the request json then, as the id is primary key, the db will remove the existing user record and also corresponding address record(with the help of cascade) and adds this new json record then createdAt becomes null as a record with same id got created again and this process is also completely unacceptable.
        //put request won't corrupt the createdAt because it only updates the existing record so updatedAt gets modified in the db. so if we use UserRequestDto then even though a person passes the id, we cant parse that field with UserRequest and leave that field because UserRequest do not have the id field in the first place
        UpdateUserFromRequest(u, userRequest);
        u.setKeycloakId(keycloakUserId);

        keyCloakAdminService.assignRealmRoleToUser(userRequest.getUsername(),
                "USER", keycloakUserId); // to assign a role to a user in keycloak before adding in the db. and here USER is the role not the user literally.
        userRepository.save(u); //it returns the saved object as well so if we want to store we can do by User savedUser = userRepository.save(user);

        //if the address id is also given along with user id in the user json not userRequestdto json(talking about before we made this dto change) then we get an error irrespective of the address id being present or absent in the db because if the address id is not present and the user id is also new, means both are not there in db, still we gonna get the error because the user id needs to be auto generated and the address id also needs to be auto generated.
        //because of onetoone in User, error always gets thrown if the given id for address is present or not present because if it is present that means it would have already linked with a User so it cant get linked with the new user
        //and for the user id passage also if the given id is equal to any of the existing user id's or any already autogenerated ids then only the PROBLEM mentioned in the above comments is seen like the data inconsistency without dto otherwise with a new id, error is only thrown because id needs to be autogenerated and the same problem would have happened to address id also when address id is also passed that is existing, if onetoone is not there.
        //non-dto case, gemini: If id is null: Hibernate treats it as a new entity and executes an INSERT SQL statement, letting the database auto-generate the ID.
        //
        //If id is provided and NEW: Hibernate attempts to find or save it with that ID. Because @GeneratedValue tells Hibernate that the database is responsible for generating IDs, manually passing a fixed ID for a new record violates the generator strategy, causing Hibernate to throw an error (usually an IdentifierGenerationException or persistent object state error).
        //
        //If id is provided and EXISTS in DB: Hibernate checks the database, sees that a row with id = 5 already exists, treats your save() call as an UPDATE, and overwrites the existing record!
        //in non-dto case: we can also throw a runtime exception from our side in the controller like: @PostMapping
        //public ResponseEntity<?> createUser(@RequestBody User user) {
        //    if (user.getId() != null) {
        //        throw new IllegalArgumentException("New users cannot be created with a manual ID!");
        //    }
        //    return ResponseEntity.ok(userRepository.save(user));
        //}
        //a record with an autogenerated id, if got deleted then the same id will never be regenerated in the same run for a different record.
    }


    public Optional<UserResponse> fetchUser(String id) {  //Optional must be used when working with streams because if we don't find any data we cant return null anymore
//        for (User user : userList) {
//            if (user.getId().equals(id)) {
//                return user;
//            }
//        }
//        return null;
//        return userList.stream()
//                .filter(user -> user.getId().equals(id))
//                .findFirst();   //optional is used in the return type because of this line because if we dont find any user we are returning null
        return userRepository.findById(String.valueOf(id)) //stream is not required here because we only gonna get a single user
                .map(this::mapToUserResponse);
    }

    public boolean updateUser(UserRequest updatedUserRequest, String id){
//        boolean flag = false;
//        for(User u : userList){
//            if(u.getId() == id){
//                userList.remove(u);
//                user.setId(u.getId());
//                userList.add(user);
//                flag = true;
//            }
//        }
//        return flag;

//        return userList.stream()   //like a for-each loop
//                .filter(u -> u.getId().equals(id))
//                .findFirst() //stops the filtering and subsequent operations when we first find our user
//                .map(existingUser -> {
//                    existingUser.setFirstName(user.getFirstName()); //found u and u became existingUser here
//                    existingUser.setLastName(user.getLastName());  // no need to set the id again because we are not changing that
//                    return true;
//                }).orElse(false); // orElse internal implementation is built like taking the value and returing it so return statement is not required.
        // return type for this function need not to be optional just because we are using streams as we are not returning the value from findFirst() or any object
        //directly here and from finFirst we are routing to map, converting Option<User> to Optional<Boolean> (<T>(means any obj)) so we can use that return type otherwise we can just use boolean
        //working with boolean true/false is easier than Optional.of(true)/ Optional.empty() simple thing to remember is if we are gonna return an obj that could be null then use Optional<T> as the return type
//        return userRepository.findById(id)
//                .map(existingUser -> {
//                    existingUser.setFirstName(user.getFirstName());
//                    existingUser.setLastName(user.getLastName());
//                    userRepository.save(existingUser);
//                    return true;
//                }).orElse(false);

        return userRepository.findById(String.valueOf(id))
                .map(existingUser -> {
                    UpdateUserFromRequest(existingUser, updatedUserRequest);// existingUser reference is also pointing to the same object as the user inside UpdateUserFromRequest does. because this reference is only copied to that when calling that method. and copy even in file explorer means create a new replica
                    userRepository.save(existingUser);
                    return true;
                }).orElse(false); //Parameters:other - the value to be returned, if no value is present. May be null.

    }

    private void UpdateUserFromRequest(User user, UserRequest userRequest) {
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());

        if(userRequest.getAddress() != null){
            Address address = new Address();
            address.setStreet(userRequest.getAddress().getStreet()); //AddressDto.getStreet()
            address.setState(userRequest.getAddress().getState());
            address.setZipcode(userRequest.getAddress().getZipcode());
            address.setCity(userRequest.getAddress().getCity());
            address.setCountry(userRequest.getAddress().getCountry());
            user.setAddress(address);
        }
    }

    private UserResponse mapToUserResponse(User user){
        UserResponse response = new UserResponse();
        response.setId(String.valueOf(user.getId()));
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());

        if(user.getAddress() != null){
            AddressDto addressDto = new AddressDto();
            addressDto.setStreet(user.getAddress().getStreet());
            addressDto.setCity(user.getAddress().getCity());
            addressDto.setState(user.getAddress().getState());
            addressDto.setCountry(user.getAddress().getCountry());
            addressDto.setZipcode(user.getAddress().getZipcode());
            response.setAddress(addressDto); //createdAt and updatedAt are not set so not shown to a person
        }
        return response; //response object is stored in the heap memory so the updates inside it persist among a process and among all the threads of the process running this section but we need to pass the response back otherwise we cant have access to the response in fetchUser and fetchAllUsers because response reference to the object is created in this method only.
    }
    //hover on any statement if you have doubt after downloading the java docs from "m".
}
