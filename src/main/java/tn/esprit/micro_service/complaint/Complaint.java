package tn.esprit.micro_service.complaint;

import static tn.esprit.micro_service.web.Errors.conflict;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import java.time.LocalDate;
import tn.esprit.micro_service.member.Member;
import tn.esprit.micro_service.order.Order;

@Entity
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Member member;
    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;
    private String subject;
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20)")
    private ComplaintStatus status = ComplaintStatus.OPEN;
    private LocalDate openedOn = LocalDate.now();
    @Version
    private long version;

    protected Complaint() {
    }

    Complaint(Member member, Order order, String subject, String description) {
        this.member = member;
        this.order = order;
        this.subject = subject.strip();
        this.description = description.strip();
    }

    void moveTo(ComplaintStatus next) {
        if (next.ordinal() <= status.ordinal()) {
            throw conflict("A " + status + " complaint cannot become " + next);
        }
        status = next;
    }

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Order getOrder() {
        return order;
    }

    public String getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }
}
