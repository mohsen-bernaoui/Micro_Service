package tn.esprit.micro_service.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class ServiceOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Category category;
    private String title;
    private String description;
    private BigDecimal price;
    private int durationDays;
    private String image;

    protected ServiceOffer() {
    }

    ServiceOffer(Category category, CatalogController.ServiceForm form) {
        update(category, form);
    }

    void update(Category category, CatalogController.ServiceForm form) {
        this.category = category;
        this.title = form.title().strip();
        this.description = form.description().strip();
        this.price = form.price();
        this.durationDays = form.durationDays();
        this.image = form.image();
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public String getImage() {
        return image;
    }
}
