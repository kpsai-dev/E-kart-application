package com.Ekart.Ekart.repository;
import com.Ekart.Ekart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndProductId(
            Long cartId,
            Long productId
    );
    List<CartItem> findByCartId(Long cartId);

    void deleteByCartId(Long cartId);
}
