package vistula.edu.pl.CRUD_App;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerRepository repository;

    public CustomerRestController(CustomerRepository repository) {
        this.repository = repository;
    }

    // GET /api/customers  and  GET /api/customers?name=John
    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll();
        }
        return repository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    public ResponseEntity<Customer> create(@RequestBody Customer body) {
        validate(body);
        Customer saved = repository.save(new Customer(
                body.getFirstName().trim(),
                body.getLastName().trim(),
                body.getSex()));
        return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @RequestBody Customer body) {
        Customer existing = repository.findById(id).orElseThrow(() -> notFound(id));
        validate(body);
        existing.setFirstName(body.getFirstName().trim());
        existing.setLastName(body.getLastName().trim());
        existing.setSex(body.getSex());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public CustomerStatistics getStatistics() {
        return new CustomerStatistics(
                repository.count(),
                "73484"
        );
    }

    public record CustomerStatistics(
            long totalCustomers,
            String contributorStudentId
    ) {}

    private void validate(Customer c) {
        if (c == null || isBlank(c.getFirstName()) || isBlank(c.getLastName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "firstName and lastName are required");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " not found");
    }
}
