package tn.esprit.micro_service.order;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReviewRepo extends JpaRepository<Review, Long> {

    @Query("select r from Review r where :serviceId is null or r.order.service.id = :serviceId order by r.id desc")
    List<Review> search(Long serviceId);

    boolean existsByOrderId(Long orderId);
}
