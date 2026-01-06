package com.shopping.platform.orders.adapters.in.rest;

import com.shopping.platform.orders.application.port.in.CreateOrderCommand;
import com.shopping.platform.orders.application.port.in.CreateOrderUseCase;
import com.shopping.platform.orders.application.port.in.OrderQueryUseCase;
import com.shopping.platform.orders.application.port.in.OrderStatusUpdateCommand;
import com.shopping.platform.orders.application.port.in.UpdateOrderStatusUseCase;
import com.shopping.platform.orders.domain.model.Order;
import com.shopping.platform.orders.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final CreateOrderUseCase createOrder;
    private final UpdateOrderStatusUseCase updateOrder;
    private final OrderQueryUseCase orderQueryUseCase;

    @PostMapping
    public ResponseEntity<String> create(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid CreateOrderCommand command) {

        return ResponseEntity.ok(createOrder.create(
                new CreateOrderCommand(jwt.getSubject(), command.getItems())
        ));
    }

    @PostMapping
    public ResponseEntity<String> create(
            @RequestHeader("Idempotency-Key") String key,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid CreateOrderCommand command) {

        return ResponseEntity.ok(createOrder.createIdempotent(
                key, jwt.getSubject(), command.getItems()));
    }

    @GetMapping("/{id}")
    public Order view(@PathVariable String id,
                      @AuthenticationPrincipal Jwt jwt) {

        Order order = orderQueryUseCase.findById(id);

        if (!order.getUserId().equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return order;
    }

    @DeleteMapping("/{id}")
    public void cancel(@PathVariable String id,
                       @AuthenticationPrincipal Jwt jwt) {

        updateOrder.update(id, new OrderStatusUpdateCommand(OrderStatus.CANCELLED));
    }

    @GetMapping
    public List<Order> myOrders(@AuthenticationPrincipal Jwt jwt) {
        return orderQueryUseCase.findByUser(jwt.getSubject());
    }


}

