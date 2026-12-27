package tn.esprit.micro_service.member;

import static tn.esprit.micro_service.web.Errors.notFound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@Transactional
public class MemberController {

    record MemberForm(@NotBlank @Size(max = 80) String name, @NotBlank @Email @Size(max = 160) String email) {
    }

    record SubscriptionForm(@NotNull SubscriptionType type) {
    }

    record SubscriptionView(SubscriptionType type, LocalDate expiresOn, boolean active) {
    }

    record MemberView(Long id, String name, String email, SubscriptionView subscription) {
        static MemberView of(Member m) {
            LocalDate expires = m.getSubscriptionExpiresOn();
            return new MemberView(m.getId(), m.getName(), m.getEmail(), expires == null ? null
                    : new SubscriptionView(m.getSubscriptionType(), expires, !expires.isBefore(LocalDate.now())));
        }
    }

    private final MemberRepo members;

    MemberController(MemberRepo members) {
        this.members = members;
    }

    @GetMapping
    List<MemberView> all() {
        return members.findAll().stream().map(MemberView::of).toList();
    }

    @GetMapping("/{id}")
    MemberView one(@PathVariable Long id) {
        return MemberView.of(find(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    MemberView register(@Valid @RequestBody MemberForm form) {
        return MemberView.of(members.saveAndFlush(new Member(form.name(), form.email())));
    }

    @PutMapping("/{id}/subscription")
    MemberView subscribe(@PathVariable Long id, @Valid @RequestBody SubscriptionForm form) {
        Member member = find(id);
        member.subscribe(form.type(), LocalDate.now());
        return MemberView.of(member);
    }

    private Member find(Long id) {
        return members.findById(id).orElseThrow(() -> notFound("member", id));
    }
}
