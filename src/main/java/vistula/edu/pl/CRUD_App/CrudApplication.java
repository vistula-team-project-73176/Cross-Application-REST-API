package vistula.edu.pl.CRUD_App;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class CrudApplication {

    private static final Logger log = LoggerFactory.getLogger(CrudApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(CrudApplication.class);
    }

    @Bean
    public CommandLineRunner loadData(ProductRepository repository) {
        return (args) -> {
            // Seed products only if the table is empty (avoids duplicates on Postgres restart)
            if (repository.count() == 0) {
                repository.save(new Product("Wireless Headphones", "Bluetooth, black", new BigDecimal("49.99"), 20));
                repository.save(new Product("Smartphone", "Android, 128 GB", new BigDecimal("599.00"), 10));
                repository.save(new Product("Laptop Backpack", "Waterproof, 15 inch", new BigDecimal("39.50"), 35));
                repository.save(new Product("Coffee Mug", "Ceramic, 350 ml", new BigDecimal("9.99"), 100));
                repository.save(new Product("Mechanical Keyboard", "RGB, hot-swappable", new BigDecimal("89.90"), 15));
            }

            log.info("Products found with findAll():");
            log.info("-------------------------------");
            for (Product product : repository.findAll()) {
                log.info(product.toString());
            }
            log.info("");
        };
    }
}