package tn.esprit.micro_service.order;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepo extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"member", "service"})
    @Query("select o from Order o where :memberId is null or o.member.id = :memberId order by o.id desc")
    List<Order> search(Long memberId);
}
