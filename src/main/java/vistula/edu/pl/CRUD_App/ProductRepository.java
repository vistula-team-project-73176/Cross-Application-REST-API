package vistula.edu.pl.CRUD_App;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // used by GET /api/products?name=...
    List<Product> findByNameContainingIgnoreCase(String name);
}