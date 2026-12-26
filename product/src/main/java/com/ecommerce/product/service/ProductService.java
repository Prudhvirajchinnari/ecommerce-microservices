package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository; // ProductRepository is just the handler and interface can be used as handler but the object that is injected we're not aware and because of this handler the object that is injected will only implement the methods that are inbuilltly declared in this interface,    Interface Detection:

//    During component scanning, Spring finds your ProductRepository interface and sees that it extends JpaRepository.
//    Proxy Generation (Bytecode Magic):
//    Spring uses JDK Dynamic Proxies or Byte Buddy to generate a full Java class at runtime (often named something like ProductRepositoryImpl or SimpleJpaRepository). This generated class implements all your repository methods (save, findById, findAll, custom queries) using an underlying EntityManager.
//    Dependency Injection:
//    Spring registers this generated object as a managed bean in the Spring Application Context.
//    Lombok @RequiredArgsConstructor Injects It:
//    Because your field is declared as private final ProductRepository productRepository;, Lombok generates a constructor for ProductService to inject the productRepository object.

    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        updateProductFromRequest(product, productRequest);
        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    private ProductResponse mapToProductResponse(Product savedProduct) {
        ProductResponse response = new ProductResponse();
        response.setId(savedProduct.getId());
        response.setName(savedProduct.getName());
        response.setActive(savedProduct.getActive());
        response.setCategory(savedProduct.getCategory());
        response.setDescription(savedProduct.getDescription());
        response.setPrice(savedProduct.getPrice());
        response.setImageUrl(savedProduct.getImageUrl());
        response.setStockQuantity(savedProduct.getStockQuantity()); //we just dont want to show createdAt and updatedAt timestamps to a person.
        return response;
    }

    private void updateProductFromRequest(Product product, ProductRequest productRequest) {
        product.setName(productRequest.getName());
        product.setCategory(productRequest.getCategory());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setImageUrl(productRequest.getImageUrl());
        product.setStockQuantity(productRequest.getStockQuantity());
    }

    public Optional<ProductResponse> updateProduct(ProductRequest productRequest, Long id) {
        ProductResponse response = new ProductResponse();
        return productRepository.findById(id)  //this return is overall method's return
                .map(existingProduct -> {
                    updateProductFromRequest(existingProduct, productRequest); //existing product passed in as reference
                    Product savedProduct = productRepository.save(existingProduct);
//                    response = mapToProductResponse(existingProduct);  this is wrong because lambda exps dont take non final ones, even if we created the response as final, then we cant assign here because final fields can't be changed
//                    so indirectly we can't access the outer fields of lambda exps. so we gonna put return at the top itself and also save operation always returns the product that is saved so
                    return mapToProductResponse(savedProduct); // this return is lambda function's return and we can put savedProduct or existingProduct as the argument.
//                }).orElseThrow(() -> new RuntimeException("Product Not Found: " + id)); //if we are not putting any orElse then we get an error if the Optional<ProductResponse> is not the return type and this is because of .map() and its better to have Optional because we dont want to throw an exception but to show a status code in the controller if the record is not found

                });

    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrue().stream() //stream because we are getting a list as response
                .map(this::mapToProductResponse)
                .collect(Collectors.toList()); //orElse or optional return type is not required here because we are returning a list of elements here so if no ProductResponses are there in the list then at least we return an empty list and not a null value like we would in findById case when returning a single ProductResponse if we did not find any Product from db.
    }

    public boolean deleteProduct(Long id) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setActive(false);
                    productRepository.save(product);
                    return true;
                }).orElse(false);
//        Product product = productRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Product Not Found"));  //not optimal
//        product.setActive(false);
//        productRepository.save(product); //we can use deleteById but we dont want to completely delete a product but to only mark it as inactive
    }

    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    public Optional<ProductResponse> getProductById(String id) {
        return productRepository.findByIdAndActiveTrue(Long.valueOf(id))
                .map(this::mapToProductResponse);
    }
}