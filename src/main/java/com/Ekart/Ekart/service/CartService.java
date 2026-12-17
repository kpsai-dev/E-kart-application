
package com.Ekart.Ekart.service;

import com.Ekart.Ekart.dto.AddToCartRequest;
import com.Ekart.Ekart.dto.CartItemResponse;
import com.Ekart.Ekart.dto.CartResponse;
import com.Ekart.Ekart.entity.Cart;
import com.Ekart.Ekart.entity.CartItem;
import com.Ekart.Ekart.entity.Product;
import com.Ekart.Ekart.entity.User;
import com.Ekart.Ekart.repository.CartItemRepository;
import com.Ekart.Ekart.repository.CartRepository;
import com.Ekart.Ekart.repository.ProductRepository;
import com.Ekart.Ekart.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public CartResponse addToCart(
            String email, AddToCartRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Product product = productRepository
                .findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (!Boolean.TRUE.equals(product.getAvailable())
                || product.getStock() == null
                || request.getQuantity() > product.getStock()) {
            throw new IllegalArgumentException("Product is unavailable or stock is insufficient");
        }

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(
                        cart.getId(), product.getId())
                .orElse(null);

        int newQuantity = request.getQuantity();

        if (item != null) {
            newQuantity += item.getQuantity();
        } else {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
        }

        if (newQuantity > product.getStock()) {
            throw new IllegalArgumentException("Requested quantity exceeds available stock");
        }

        item.setQuantity(newQuantity);
        item.setPrice(product.getPrice());

        cartItemRepository.save(item);
        return getCart(email);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElse(null);

        if (cart == null) {
            return new CartResponse(null, List.of(), BigDecimal.ZERO);
        }

        List<CartItemResponse> items =
                cartItemRepository.findByCartId(cart.getId())
                        .stream()
                        .map(item -> new CartItemResponse(
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getPrice(),
                                item.getQuantity(),
                                item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))).toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), items, total);
    }


    @Transactional
    public CartResponse updateQuantity(
            String email, Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found in cart"));

        Product product = item.getProduct();

        if (!Boolean.TRUE.equals(product.getAvailable())
                || product.getStock() == null
                || quantity > product.getStock()) {
            throw new IllegalArgumentException("Requested quantity exceeds available stock");
        }

        item.setQuantity(quantity);
        item.setPrice(product.getPrice());
        cartItemRepository.save(item);
        return getCart(email);
    }

    @Transactional
    public CartResponse removeItem(String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found in cart"));

        cartItemRepository.delete(item);
        return getCart(email);
    }

}
