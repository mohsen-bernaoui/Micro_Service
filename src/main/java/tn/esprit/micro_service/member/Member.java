package tn.esprit.micro_service.member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20)")
    private SubscriptionType subscriptionType;
    private LocalDate subscriptionExpiresOn;

    protected Member() {
    }

    Member(String name, String email) {
        this.name = name.strip();
        this.email = email.strip().toLowerCase(java.util.Locale.ROOT);
    }

    /** Renewing early keeps the time already paid for. */
    void subscribe(SubscriptionType type, LocalDate today) {
        LocalDate from = subscriptionExpiresOn != null && subscriptionExpiresOn.isAfter(today)
                ? subscriptionExpiresOn : today;
        subscriptionType = type;
        subscriptionExpiresOn = from.plusMonths(type.months);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public SubscriptionType getSubscriptionType() {
        return subscriptionType;
    }

    public LocalDate getSubscriptionExpiresOn() {
        return subscriptionExpiresOn;
    }
}
