package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/simulate")
    public ResponseEntity<String> simulateFailure(@RequestParam(defaultValue = "false") boolean fail){
        if(fail){
            throw new RuntimeException("Simulated Failure for Testing");
        }
        return ResponseEntity.ok("product service is ok");
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest productRequest){
        return new ResponseEntity<ProductResponse>(productService.createProduct(productRequest), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(){
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/by/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable String id){
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@RequestBody ProductRequest productRequest,
                                                         @PathVariable Long id){
        return productService.updateProduct(productRequest, id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build()); // service returned us the optional product response and if we get the response then map gets executed and if the Optional product response is empty then orElseGet will
//    only the anonymous class implementation kind of lambda exps need to have return not like the above ones(() -> ResponseEntity.notFound().build())

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ProductResponse> deleteProduct(@PathVariable Long id) { //in postman: http://localhost:8080/api/products/1, here it has to be "id" only, not anything otherwise the mapping won't be done with uri for the value inside {} because we used PathVariable
        boolean deleted = productService.deleteProduct(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/{search}") // in postman: http://localhost:8080/api/products/search?keyword=iphon so, id here is the placeholder for "search" or you can put as(http://localhost:8080/api/products/s?keyword=ip) and it still works because
//    now id acts as a placeholder for "s", id means it doesn't have to be long or something because we did not use @PathVariable Long id and for PathVariable, the name of the variable should be same as that of the name inside {} in the uri, and  its better if we put any other thing other than id inside {} of URI. and placeholder replacement existence in the URI from postman is not required if we dont use {} here
//    but for RequestParam, id  behaves as a placeholder for any name in the uri after /api/products, and we select Params in postman to pass keyword and value and not body -> raw  to pass a json like we do, when we use RequestBody
    public ResponseEntity<List<ProductResponse>> searchProducts(@RequestParam String keyword) { // the value of the keyword passed for the key "keyword" in the URI is what stored in the String keyword here
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }
}
