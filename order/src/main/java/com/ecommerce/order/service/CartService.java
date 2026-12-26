package com.ecommerce.order.service;

import com.ecommerce.order.clients.ProductServiceClient;
import com.ecommerce.order.clients.UserServiceClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.model.CartItem;
//import com.app.ecom.model.Product;
//import com.app.ecom.model.User;
import com.ecommerce.order.repository.CartItemRepository;
//import com.app.ecom.repository.ProductRepository;
//import com.app.ecom.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional // means delete operations should also be able to get performed. not because we are using deleteMapping in the controller because we also did use deletemapping in ProductController but transactional is not used in Product Service because we are only updating and saving back but here we are using the delete operation provided by JPA with our custom method so...
public class CartService {

//    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
//    private final UserRepository userRepository; //we need to get the User with userid and add that with cart details in CartItem table because CartItem entity is accepting the User and Product that's why we get product also with productRepository and product id which is present in CartItemRequest.
    private final ProductServiceClient productServiceClient;
    private final UserServiceClient userServiceClient;

    int attempt = 0;

//    @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallBack")
    @Retry(name = "retryBreaker", fallbackMethod = "addToCartFallBack") //in the name place we can use the circuitbreaker configuration name from the order yml also which is product-service but the retry configs we set in the order yml wont be applied
    public boolean addToCart(String userId, CartItemRequest request) {
        System.out.println("Attempt count:" + ++attempt);
        //Look for product
        ProductResponse productResponse = productServiceClient.getProductDetails(request.getProductId()); //Optional is not used now because optional case is already handled in ProductController. so in empty case we get a status json and null body and which is handled below
        if(productResponse == null) return false;

        if(productResponse.getStockQuantity() < request.getQuantity()) return false; //product quantity availability check in the db.

        UserResponse userResponse = userServiceClient.getUserDetails(userId);
        if(userResponse == null){ // as we may gonna get a notfound status code with an empty json from usercontroller
            return false;
        }

//        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId)); // conversion to Long
//        if(userOpt.isEmpty()) return false;
//
//        User user = userOpt.get();

        CartItem existingCartitem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId()); //custom method used from repo
        if(existingCartitem != null){
            //if this product is already in the cart for the same user then the quantity only should be updated instead of adding the item again as a new entry in the cart.
            existingCartitem.setQuantity(existingCartitem.getQuantity() + request.getQuantity());
            existingCartitem.setPrice(BigDecimal.valueOf(1000.00)); //existingcartitem quantity is already updated in the above step with request quantity so when updating the price in the existingcartitem, we dont have to consider the request quantity and multiply with product price and add.
            cartItemRepository.save(existingCartitem);  // so addToCart for post mapping can also be used as put mapping because of this above if block
        }else{
            //Create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(cartItem);
        }

        return true; //if the program control reached till here that means we are successful in updating or adding the cart item
    }

    public boolean addToCartFallBack(String userId,
                                     CartItemRequest request, Exception e) { //fallback method need to have all the parameters as that of the method that this is protecting and along with an exception which is needed.
        e.printStackTrace();
        return false;
    }

    public boolean deleteItemFromCart(String userId, String productId) {
//        Optional<Product> productOpt = productRepository.findById(productId); //Optional is used because if we get null then we can have Optional.empty().
//        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId)); // conversion to Long

        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if(cartItem != null){
            cartItemRepository.delete(cartItem);
            return true;
        }

        //below approach is not ideal because we are using map and map dealing with Optional is not lazy in java like dealing with stream so if we replace map with ifPresent for Optional then below approach would work.
//        userOpt.flatMap(user ->    //flatMap is used because the inside map will already return an Optional object and if here also if we put map then it becomes a nested Optional object
//                productOpt.map(product -> { // .map() automatically unwraps the actual object present inside the productOpt because of the lambda exp inside so no .get() is required to get the Object from the Optional type.
//                    cartItemRepository.deleteByUserAndProduct(user, product);
//                    return true; // as this lambda exp is an anonymous class impl, a return is expected.
//                })
//        );

        return false; // if the above true is not returned
    }

    public List<CartItem> getCart(String userId) {
//        return cartItemRepository.findByUserId(Long.valueOf(userId)); //you may think the response json will only contain the fields of the cartItem table in the db but no, it contains everything that is there in the cartItem model because JPA resolves the table to entity when giving us the response.
//        //like we dont get: id, user_id, product_id, quantity, price, creationTimestamp and updatedTimestamp but we get: id, user, product, quantity, price, creationTimestamp and updatedTimestamp that means we get the complete user and product also as mentioned in the CartItem model, those user_id and product_id are just for the table and for relation
//          you may think that we dont have userId in cartItem model only user is there then how does findByUserId works, but it works because hibernate writes a query in such a way that it finds the user and goes inside and filter with id of that user and this is not working just because the linking is done with the user using user_id name in db.
//        return userRepository.findById(Long.valueOf(userId))
//                .map(cartItemRepository::findByUser)
//                .orElseGet(List::of); //map is used along with the findById and not stream so findById will return Optional to that map is used so findByUser or findByUserId(both the methods give same response) will return a List of cart items of that user because that's how those methods are defined in the repository but that List is again inside an Optional so either we use return type as Optional list or we use orElseGet
//                .orElseGet() takes a Supplier<T> functional interface (like any sort of lambda exp that impl that func interface). A supplier takes no parameters and returns a value. .orElse(List.of()) (Eager Execution):
//Java creates the List.of() object in memory every single time the line is executed, regardless of whether the Optional is empty or has data.
//.orElseGet(List::of) (Lazy Execution): The empty list is only created/instantiated if the Optional is actually empty. If the Optional contains data, List::of is never invoked. orElse blocks will only be executed if we don't find anything
        return cartItemRepository.findByUserId(userId);

    }

    public void clearCart(String userId) {
//        userRepository.findById(Long.valueOf(userId)).ifPresent(
//                cartItemRepository::deleteByUser // we can also have deleteByUserId and we can't do: cartItemRepository.deleteByUser(user); because we get an error as this is an eager execution and we need lazy execution like only delete when user is present and for ifPresent we dont need orElse block like map do
                //auto passage of user is done for deleteByUser and this auto passage is only applicable for user and not userId when deleteByUserId is used because findById above gets us the user
//        );
        cartItemRepository.deleteByUserId(userId);
    }
}
