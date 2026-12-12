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
    ServiceClients(RestClient.Builder builder,
                   @Value("${services.client.name:client-service}") String clientService,
                   @Value("${services.property.name:property-service}") String propertyService){
        this.client=builder.build(); this.clientService=clientService; this.propertyService=propertyService;
    }
    void requireClient(Long id){check(clientService,"/api/clients/"+id,"Client does not exist");}
    void requireProperty(Long id){check(propertyService,"/api/properties/"+id,"Property does not exist");}
    private void check(String service,String path,String message){
        try{client.get().uri("http://{service}{path}",service,path).retrieve().toBodilessEntity();}
        catch(RestClientResponseException ex){if(ex.getStatusCode().value()==404)throw new NotFoundException(message);throw ex;}
    }
}

