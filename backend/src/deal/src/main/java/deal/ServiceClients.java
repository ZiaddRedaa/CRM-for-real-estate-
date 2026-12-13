package deal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Configuration
class RestClientConfiguration {
    @Bean @LoadBalanced RestClient.Builder loadBalancedRestClientBuilder() { return RestClient.builder(); }
}

@Component
class ServiceClients {
    private final RestClient client;
    private final String clientService;
    private final String propertyService;
    private final String clientLookupToken;

    ServiceClients(RestClient.Builder builder,
                   @Value("${services.client.name:client-service}") String clientService,
                   @Value("${services.property.name:property-service}") String propertyService,
                   @Value("${CLIENT_LOOKUP_TOKEN:}") String clientLookupToken) {
        this.client = builder.build(); this.clientService = clientService; this.propertyService = propertyService;
        this.clientLookupToken = clientLookupToken;
    }
    void requireClient(Long id) {
        try {
            client.head().uri("http://{service}/internal/clients/{id}", clientService, id)
                .header("X-Client-Lookup-Token", clientLookupToken).retrieve().toBodilessEntity();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) throw new NotFoundException("Client does not exist");
            throw ex;
        }
    }
    String propertyStatus(Long id) {
        PropertySnapshot response = client.get().uri("http://{service}/api/properties/{id}", propertyService, id)
                .retrieve().body(PropertySnapshot.class);
        if (response == null || response.status() == null) throw new IllegalStateException("Property Service returned no status");
        return response.status();
    }
    void setPropertyStatus(Long id, String status) {
        client.patch().uri("http://{service}/api/properties/{id}/status", propertyService, id)
                .body(new PropertyStatusRequest(status)).retrieve().toBodilessEntity();
    }
    record PropertySnapshot(Long id, String status) {}
    record PropertyStatusRequest(String status) {}
}

