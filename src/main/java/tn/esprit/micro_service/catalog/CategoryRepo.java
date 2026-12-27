package tn.esprit.micro_service.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepo extends JpaRepository<Category, Long> {

    @Query("select avg(r.rating) from Review r where r.order.service.category.id = :id")
    Double averageRating(Long id);

    @Query("select count(s) from ServiceOffer s where s.category.id = :id")
    long countServices(Long id);
}
