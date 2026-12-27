package tn.esprit.micro_service.catalog;

import static tn.esprit.micro_service.web.Errors.notFound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Transactional
public class CatalogController {

    record CategoryForm(@NotBlank @Size(max = 80) String name, @Size(max = 500) String description) {
    }

    record CategoryView(Long id, String name, String description, long services, Double averageRating) {
    }

    record ServiceForm(@NotNull Long categoryId,
                       @NotBlank @Size(max = 120) String title,
                       @NotBlank @Size(max = 2000) String description,
                       @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal price,
                       @Positive int durationDays,
                       @Size(max = 500) String image) {
    }

    record ServiceView(Long id, Long categoryId, String category, String title, String description,
                       BigDecimal price, int durationDays, String image) {
        static ServiceView of(ServiceOffer s) {
            return new ServiceView(s.getId(), s.getCategory().getId(), s.getCategory().getName(), s.getTitle(),
                    s.getDescription(), s.getPrice(), s.getDurationDays(), s.getImage());
        }
    }

    private final CategoryRepo categories;
    private final ServiceRepo services;

    CatalogController(CategoryRepo categories, ServiceRepo services) {
        this.categories = categories;
        this.services = services;
    }

    @GetMapping("/categories")
    List<CategoryView> categories() {
        return categories.findAll().stream().map(this::view).toList();
    }

    @GetMapping("/categories/{id}")
    CategoryView category(@PathVariable Long id) {
        return view(findCategory(id));
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    CategoryView addCategory(@Valid @RequestBody CategoryForm form) {
        return view(categories.saveAndFlush(new Category(form.name(), form.description())));
    }

    @PutMapping("/categories/{id}")
    CategoryView updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryForm form) {
        Category category = findCategory(id);
        category.rename(form.name(), form.description());
        categories.flush();
        return view(category);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCategory(@PathVariable Long id) {
        categories.delete(findCategory(id));
        categories.flush();
    }

    @GetMapping("/services")
    List<ServiceView> services(@RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) String q) {
        return services.search(categoryId, q).stream().map(ServiceView::of).toList();
    }

    @GetMapping("/services/{id}")
    ServiceView service(@PathVariable Long id) {
        return ServiceView.of(findService(id));
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    ServiceView addService(@Valid @RequestBody ServiceForm form) {
        return ServiceView.of(services.save(new ServiceOffer(findCategory(form.categoryId()), form)));
    }

    @PutMapping("/services/{id}")
    ServiceView updateService(@PathVariable Long id, @Valid @RequestBody ServiceForm form) {
        ServiceOffer service = findService(id);
        service.update(findCategory(form.categoryId()), form);
        return ServiceView.of(service);
    }

    @DeleteMapping("/services/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteService(@PathVariable Long id) {
        services.delete(findService(id));
        services.flush();
    }

    private CategoryView view(Category c) {
        return new CategoryView(c.getId(), c.getName(), c.getDescription(),
                categories.countServices(c.getId()), categories.averageRating(c.getId()));
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> notFound("category", id));
    }

    private ServiceOffer findService(Long id) {
        return services.findById(id).orElseThrow(() -> notFound("service", id));
    }
}
