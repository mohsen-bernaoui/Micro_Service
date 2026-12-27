package tn.esprit.micro_service.complaint;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ComplaintRepo extends JpaRepository<Complaint, Long> {

    @Query("select c from Complaint c where :status is null or c.status = :status order by c.id desc")
    List<Complaint> search(ComplaintStatus status);
}
