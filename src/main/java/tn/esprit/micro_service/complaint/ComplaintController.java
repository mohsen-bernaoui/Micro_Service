package tn.esprit.micro_service.complaint;

import static tn.esprit.micro_service.web.Errors.badRequest;
import static tn.esprit.micro_service.web.Errors.notFound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
import tn.esprit.micro_service.member.MemberRepo;
import tn.esprit.micro_service.order.Order;
import tn.esprit.micro_service.order.OrderRepo;

@RestController
@RequestMapping("/api/complaints")
@Transactional
public class ComplaintController {

    record ComplaintForm(@NotNull Long memberId, Long orderId,
                         @NotBlank @Size(max = 160) String subject,
                         @NotBlank @Size(max = 2000) String description) {
    }

    record StatusForm(@NotNull ComplaintStatus status) {
    }

    record ComplaintView(Long id, Long memberId, Long orderId, String subject, String description,
                         ComplaintStatus status, LocalDate openedOn) {
        static ComplaintView of(Complaint c) {
            return new ComplaintView(c.getId(), c.getMember().getId(),
                    c.getOrder() == null ? null : c.getOrder().getId(),
                    c.getSubject(), c.getDescription(), c.getStatus(), c.getOpenedOn());
        }
    }

    private final ComplaintRepo complaints;
    private final MemberRepo members;
    private final OrderRepo orders;

    ComplaintController(ComplaintRepo complaints, MemberRepo members, OrderRepo orders) {
        this.complaints = complaints;
        this.members = members;
        this.orders = orders;
    }

    @GetMapping
    List<ComplaintView> list(@RequestParam(required = false) ComplaintStatus status) {
        return complaints.search(status).stream().map(ComplaintView::of).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ComplaintView open(@Valid @RequestBody ComplaintForm form) {
        var member = members.findById(form.memberId()).orElseThrow(() -> notFound("member", form.memberId()));
        Order order = null;
        if (form.orderId() != null) {
            order = orders.findById(form.orderId()).orElseThrow(() -> notFound("order", form.orderId()));
            if (!order.getMember().getId().equals(member.getId())) {
                throw badRequest("That order belongs to another member");
            }
        }
        return ComplaintView.of(complaints.save(new Complaint(member, order, form.subject(), form.description())));
    }

    @PatchMapping("/{id}/status")
    ComplaintView move(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        Complaint complaint = complaints.findById(id).orElseThrow(() -> notFound("complaint", id));
        complaint.moveTo(form.status());
        return ComplaintView.of(complaint);
    }
}
