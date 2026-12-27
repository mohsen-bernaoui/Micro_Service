package tn.esprit.micro_service.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ServiceRepo extends JpaRepository<ServiceOffer, Long> {

    @EntityGraph(attributePaths = "category")
    @Query("""
            select s from ServiceOffer s
            where (:categoryId is null or s.category.id = :categoryId)
              and (:q is null or lower(s.title) like lower(concat('%', :q, '%')))
            order by s.title""")
    List<ServiceOffer> search(Long categoryId, String q);
}
