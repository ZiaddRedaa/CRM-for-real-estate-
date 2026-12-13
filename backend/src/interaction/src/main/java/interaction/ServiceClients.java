package interaction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Configuration
class RestClientConfiguration {
    @Bean @LoadBalanced RestClient.Builder loadBalancedRestClientBuilder(){return RestClient.builder();}
}

@Component
class ServiceClients {
    private final RestClient client; private final String clientService; private final String propertyService;
    private final String clientLookupToken;
    ServiceClients(RestClient.Builder builder,
                   @Value("${services.client.name:client-service}") String clientService,
                   @Value("${services.property.name:property-service}") String propertyService,
                   @Value("${CLIENT_LOOKUP_TOKEN:}") String clientLookupToken){
        this.client=builder.build(); this.clientService=clientService; this.propertyService=propertyService;
        this.clientLookupToken=clientLookupToken;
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
    void requireProperty(Long id){check(propertyService,"/api/properties/"+id,"Property does not exist");}
    private void check(String service,String path,String message){
        try{client.get().uri("http://{service}{path}",service,path).retrieve().toBodilessEntity();}
        catch(RestClientResponseException ex){if(ex.getStatusCode().value()==404)throw new NotFoundException(message);throw ex;}
    }
}

