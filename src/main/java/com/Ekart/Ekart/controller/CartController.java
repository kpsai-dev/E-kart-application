
package com.Ekart.Ekart.controller;

import com.Ekart.Ekart.dto.AddToCartRequest;
import com.Ekart.Ekart.dto.CartResponse;
import com.Ekart.Ekart.service.CartService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public CartResponse addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddToCartRequest request) {

        return cartService.addToCart(
                userDetails.getUsername(), request);
    }

    @GetMapping
    public CartResponse getCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        return cartService.getCart(userDetails.getUsername());
    }

    @PutMapping("/items/{productId}")
    public CartResponse updateQuantity(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        return cartService.updateQuantity(
                userDetails.getUsername(), productId, quantity);
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId) {

        return cartService.removeItem(
                userDetails.getUsername(), productId);
    }

}
