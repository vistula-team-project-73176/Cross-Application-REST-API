package vistula.edu.pl.CRUD_App;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class PartnerProductClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PartnerProduct(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Integer stock
    ) {}

    private final RestClient client;

    public PartnerProductClient(@Value("${partner.api.url}") String partnerUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));

        client = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(partnerUrl)
                .build();
    }

    public Optional<List<PartnerProduct>> fetchProducts() {
        try {
            List<PartnerProduct> products = client.get()
                    .uri("/api/products")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PartnerProduct>>() {});

            return Optional.ofNullable(products);
        } catch (RestClientException e) {
            // The local product features should still work if the partner app is unavailable.
            return Optional.empty();
        }
    }
}