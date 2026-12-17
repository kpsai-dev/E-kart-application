
package com.Ekart.Ekart.controller;

import com.Ekart.Ekart.dto.OrderResponse;
import com.Ekart.Ekart.service.OrderService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(
            @AuthenticationPrincipal UserDetails userDetails) {

        return orderService.placeOrder(
                userDetails.getUsername());
    }


    @GetMapping
    public List<OrderResponse> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails) {

        return orderService.getMyOrders(
                userDetails.getUsername());
    }

    @GetMapping("/{orderId}")
    public OrderResponse getMyOrderById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        return orderService.getMyOrderById(
                userDetails.getUsername(), orderId);
    }


    @PatchMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        return orderService.cancelOrder(
                userDetails.getUsername(), orderId);
    }

}
