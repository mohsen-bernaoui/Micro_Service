package tn.esprit.micro_service.order;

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
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import tn.esprit.micro_service.catalog.ServiceOffer;
import tn.esprit.micro_service.member.Member;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Member member;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ServiceOffer service;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20)")
    private OrderStatus status = OrderStatus.PENDING;
    private BigDecimal price;
    private LocalDate orderedOn = LocalDate.now();
    @Version
    private long version;

    protected Order() {
    }

    Order(Member member, ServiceOffer service) {
        this.member = member;
        this.service = service;
        this.price = service.getPrice(); // the price agreed to, whatever the offer costs later
    }

    void moveTo(OrderStatus next) {
        if (!status.canBecome(next)) {
            throw conflict("A " + status + " order cannot become " + next);
        }
        status = next;
    }

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public ServiceOffer getService() {
        return service;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LocalDate getOrderedOn() {
        return orderedOn;
    }
}
