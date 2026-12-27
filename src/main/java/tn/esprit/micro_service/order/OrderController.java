package tn.esprit.micro_service.order;

import static tn.esprit.micro_service.web.Errors.conflict;
import static tn.esprit.micro_service.web.Errors.notFound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.micro_service.catalog.ServiceRepo;
import tn.esprit.micro_service.member.MemberRepo;

@RestController
@RequestMapping("/api")
@Transactional
public class OrderController {

    record OrderForm(@NotNull Long memberId, @NotNull Long serviceId) {
    }

    record StatusForm(@NotNull OrderStatus status) {
    }

    record ReviewForm(@Min(1) @Max(5) int rating, @Size(max = 1000) String comment) {
    }

    record OrderView(Long id, Long memberId, String member, Long serviceId, String service,
                     OrderStatus status, BigDecimal price, LocalDate orderedOn) {
        static OrderView of(Order o) {
            return new OrderView(o.getId(), o.getMember().getId(), o.getMember().getName(), o.getService().getId(),
                    o.getService().getTitle(), o.getStatus(), o.getPrice(), o.getOrderedOn());
        }
    }

    record ReviewView(Long id, Long orderId, int rating, String comment, LocalDate reviewedOn) {
        static ReviewView of(Review r) {
            return new ReviewView(r.getId(), r.getOrder().getId(), r.getRating(), r.getComment(), r.getReviewedOn());
        }
    }

    private final OrderRepo orders;
    private final ReviewRepo reviews;
    private final MemberRepo members;
    private final ServiceRepo services;

    OrderController(OrderRepo orders, ReviewRepo reviews, MemberRepo members, ServiceRepo services) {
        this.orders = orders;
        this.reviews = reviews;
        this.members = members;
        this.services = services;
    }

    @GetMapping("/orders")
    List<OrderView> list(@RequestParam(required = false) Long memberId) {
        return orders.search(memberId).stream().map(OrderView::of).toList();
    }

    @GetMapping("/orders/{id}")
    OrderView one(@PathVariable Long id) {
        return OrderView.of(find(id));
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    OrderView place(@Valid @RequestBody OrderForm form) {
        var member = members.findById(form.memberId()).orElseThrow(() -> notFound("member", form.memberId()));
        var service = services.findById(form.serviceId()).orElseThrow(() -> notFound("service", form.serviceId()));
        return OrderView.of(orders.save(new Order(member, service)));
    }

    @PatchMapping("/orders/{id}/status")
    OrderView move(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        Order order = find(id);
        order.moveTo(form.status());
        return OrderView.of(order);
    }

    @PostMapping("/orders/{id}/review")
    @ResponseStatus(HttpStatus.CREATED)
    ReviewView review(@PathVariable Long id, @Valid @RequestBody ReviewForm form) {
        Order order = find(id);
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw conflict("Only a completed order can be reviewed");
        }
        if (reviews.existsByOrderId(id)) {
            throw conflict("This order already has a review");
        }
        return ReviewView.of(reviews.saveAndFlush(new Review(order, form.rating(), form.comment())));
    }

    @GetMapping("/reviews")
    List<ReviewView> reviews(@RequestParam(required = false) Long serviceId) {
        return reviews.search(serviceId).stream().map(ReviewView::of).toList();
    }

    private Order find(Long id) {
        return orders.findById(id).orElseThrow(() -> notFound("order", id));
    }
}
