package btvn.ex3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShoppingCartService {

    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public ShoppingCartService(ProductRepository productRepository,
                               CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    public void addProductToCart(String userId,
                                 String productId,
                                 int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("Not enough stock");
        }

        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElse(new ShoppingCart(userId));

        CartItem existingItem = cart.getItems()
                .stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {

            int newQuantity = existingItem.getQuantity() + quantity;

            if (newQuantity > product.getStock()) {
                throw new IllegalArgumentException("Not enough stock");
            }

            existingItem.setQuantity(newQuantity);

        } else {

            cart.getItems().add(
                    new CartItem(
                            productId,
                            quantity,
                            product.getPrice()
                    )
            );
        }

        cartRepository.save(cart);
    }

    public void updateProductQuantity(String userId,
                                      String productId,
                                      int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Not enough stock");
        }

        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cart not found"));

        CartItem item = cart.getItems()
                .stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Item not found"));

        item.setQuantity(quantity);

        // luôn cập nhật giá mới nhất
        item.setPrice(product.getPrice());

        cartRepository.save(cart);
    }

    public void removeProductFromCart(String userId,
                                      String productId) {

        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cart not found"));

        cart.getItems()
                .removeIf(i -> i.getProductId().equals(productId));

        cartRepository.save(cart);
    }
}