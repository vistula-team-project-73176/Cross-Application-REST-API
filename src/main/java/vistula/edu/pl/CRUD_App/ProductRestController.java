package vistula.edu.pl.CRUD_App;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    private final ProductRepository repository;

    public ProductRestController(ProductRepository repository) {
        this.repository = repository;
    }

    // GET /api/products  and  GET /api/products?name=phone
    @GetMapping
    public List<Product> getAll(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNameContainingIgnoreCase(name);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product body) {
        validate(body);
        Product saved = repository.save(new Product(
                body.getName().trim(),
                body.getDescription() == null ? "" : body.getDescription().trim(),
                body.getPrice(),
                body.getStock()));
        return ResponseEntity.created(URI.create("/api/products/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product body) {
        Product existing = repository.findById(id).orElseThrow(() -> notFound(id));
        validate(body);
        existing.setName(body.getName().trim());
        existing.setDescription(body.getDescription() == null ? "" : body.getDescription().trim());
        existing.setPrice(body.getPrice());
        existing.setStock(body.getStock());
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
    public ProductStatistics getStatistics() {
        return new ProductStatistics(
                repository.count(),
                "73176"
        );
    }

    public record ProductStatistics(
            long totalProducts,
            String contributorStudentId
    ) {}

    private void validate(Product p) {
        if (p == null || isBlank(p.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "name is required");
        }
        if (p.getPrice() == null || p.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "price must be greater than 0");
        }
        if (p.getStock() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "stock cannot be negative");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found");
    }
}