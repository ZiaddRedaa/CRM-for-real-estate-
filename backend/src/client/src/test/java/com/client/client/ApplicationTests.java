package com.client.client;

import com.client.client.repo.Repository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:client-tests;MODE=MSSQLServer",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false",
    "client.auth.base-url=http://auth.test",
    "client.deal.base-url=http://deal.test",
    "client.lookup-token=internal-test-token"
})
@AutoConfigureMockMvc
class ApplicationTests {
    private static final String CLIENTS = "/api/clients";
    private static final String AGENT = "Bearer agent-token";
    private static final String ADMIN = "Bearer admin-token";
    private static final String MANAGER = "Bearer manager-token";

    @Autowired MockMvc mvc;
    @Autowired Repository clients;
    @Autowired Upstreams upstreams;

    @BeforeEach
    void reset() {
        clients.deleteAll();
        upstreams.dealBody = "[]";
        upstreams.dealStatus = HttpStatus.OK;
        upstreams.expectedDealQuery = null;
    }

    @Test
    void agentCreatesAndAdminReadsClient() throws Exception {
        int id = createClient();
        upstreams.expectedDealQuery = "clientId=" + id;

        mvc.perform(get(CLIENTS + "/{id}", id).header(HttpHeaders.AUTHORIZATION, ADMIN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.name").value("أحمد علي"))
            .andExpect(jsonPath("$.phone").value("01012345678"))
            .andExpect(jsonPath("$.propertyType").value("APARTMENT"))
            .andExpect(jsonPath("$.minBudget").value(1500000))
            .andExpect(jsonPath("$.maxBudget").value(2200000))
            .andExpect(jsonPath("$.address").value("مدينة نصر، القاهرة"))
            .andExpect(jsonPath("$.createdBy").value(17))
            .andExpect(jsonPath("$.dealStatus").value("NOT_STARTED"));
    }

    @ParameterizedTest
    @CsvSource({"INQUIRY,IN_PROGRESS", "CLOSED,SUCCEEDED", "LOST,FAILED"})
    void managerSeesLatestDealStatus(String latestStage, String dealStatus) throws Exception {
        int id = createClient();
        upstreams.dealBody = """
            [{"id":10,"clientId":%d,"stage":"%s"},{"id":9,"clientId":%d,"stage":"LOST"}]
            """.formatted(id, latestStage, id);

        mvc.perform(get(CLIENTS).header(HttpHeaders.AUTHORIZATION, MANAGER))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].dealStatus").value(dealStatus));
    }

    @Test
    void roleChecksAndMissingCredentials() throws Exception {
        mvc.perform(get(CLIENTS)).andExpect(status().isUnauthorized());
        mvc.perform(post(CLIENTS).contentType(MediaType.APPLICATION_JSON).content(clientJson()))
            .andExpect(status().isUnauthorized());
        mvc.perform(get(CLIENTS).header(HttpHeaders.AUTHORIZATION, AGENT)).andExpect(status().isForbidden());
        mvc.perform(get(CLIENTS + "/1").header(HttpHeaders.AUTHORIZATION, AGENT)).andExpect(status().isForbidden());
        mvc.perform(post(CLIENTS).header(HttpHeaders.AUTHORIZATION, ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content(clientJson()))
            .andExpect(status().isForbidden());
        mvc.perform(post(CLIENTS).header(HttpHeaders.AUTHORIZATION, MANAGER)
                .contentType(MediaType.APPLICATION_JSON).content(clientJson()))
            .andExpect(status().isForbidden());
        mvc.perform(post(CLIENTS).header(HttpHeaders.AUTHORIZATION, "Bearer expired-token")
                .contentType(MediaType.APPLICATION_JSON).content(clientJson()))
            .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"[\"APARTMENT\",\"VILLA\"]", "\"HOUSE\"", "0", "null"})
    void propertyTypeMustBeOneOfTheAllowedValues(String rawType) throws Exception {
        mvc.perform(post(CLIENTS).header(HttpHeaders.AUTHORIZATION, AGENT)
                .contentType(MediaType.APPLICATION_JSON).content(clientJson().replace("\"APARTMENT\"", rawType)))
            .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2300000", "-1", "1500000.0001"})
    void invalidBudgetsAreRejected(String minBudget) throws Exception {
        mvc.perform(post(CLIENTS).header(HttpHeaders.AUTHORIZATION, AGENT)
                .contentType(MediaType.APPLICATION_JSON).content(clientJson().replace("1500000", minBudget)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void internalLookupRequiresTokenAndExposesOnlyExistence() throws Exception {
        int id = createClient();
        String path = "/internal/clients/{id}";
        mvc.perform(head(path, id)).andExpect(status().isUnauthorized());
        mvc.perform(head(path, id).header("X-Client-Lookup-Token", "wrong-token"))
            .andExpect(status().isUnauthorized());
        mvc.perform(head(path, id).header("X-Client-Lookup-Token", "internal-test-token"))
            .andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(head(path, id + 1).header("X-Client-Lookup-Token", "internal-test-token"))
            .andExpect(status().isNotFound());
    }

    @Test
    void dealServiceOutageDoesNotReportThatDealNeverStarted() throws Exception {
        int id = createClient();
        upstreams.expectedDealQuery = "clientId=" + id;
        upstreams.dealStatus = HttpStatus.SERVICE_UNAVAILABLE;

        mvc.perform(get(CLIENTS + "/{id}", id).header(HttpHeaders.AUTHORIZATION, ADMIN))
            .andExpect(status().isServiceUnavailable());
    }

    private int createClient() throws Exception {
        String response = mvc.perform(post(CLIENTS).header(HttpHeaders.AUTHORIZATION, AGENT)
                .contentType(MediaType.APPLICATION_JSON).content(clientJson()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").doesNotExist())
            .andExpect(jsonPath("$.dealStatus").doesNotExist())
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private static String clientJson() {
        return """
            {
              "name":"أحمد علي",
              "phone":"01012345678",
              "propertyType":"APARTMENT",
              "minBudget":1500000,
              "maxBudget":2200000,
              "address":"مدينة نصر، القاهرة"
            }
            """;
    }

    static class Upstreams {
        private String dealBody;
        private HttpStatus dealStatus;
        private String expectedDealQuery;

        MockClientHttpRequest request(URI uri, HttpMethod method) {
            return new MockClientHttpRequest(method, uri) {
                @Override
                protected ClientHttpResponse executeInternal() {
                    assertThat(method).isEqualTo(HttpMethod.GET);
                    if ("auth.test".equals(uri.getHost())) {
                        assertThat(uri.getPath()).isEqualTo("/api/users/me");
                        return switch (getHeaders().getFirst(HttpHeaders.AUTHORIZATION)) {
                            case AGENT -> profile(17, "AGENT");
                            case ADMIN -> profile(1, "ADMIN");
                            case MANAGER -> profile(2, "MANEGARE");
                            default -> response("", HttpStatus.UNAUTHORIZED);
                        };
                    }
                    assertThat(uri.getHost()).isEqualTo("deal.test");
                    assertThat(uri.getPath()).isEqualTo("/deals");
                    assertThat(uri.getQuery()).isEqualTo(expectedDealQuery);
                    return response(dealBody, dealStatus);
                }
            };
        }

        private static ClientHttpResponse profile(int id, String role) {
            return response("""
                {"id":%d,"role":"%s","status":"ACTIVE"}
                """.formatted(id, role), HttpStatus.OK);
        }

        private static ClientHttpResponse response(String body, HttpStatus status) {
            var response = new MockClientHttpResponse(body.getBytes(StandardCharsets.UTF_8), status);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return response;
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Overrides {
        @Bean
        Upstreams upstreams() {
            return new Upstreams();
        }

        @Bean
        RestClient.Builder restClientBuilder(Upstreams upstreams) {
            return RestClient.builder().requestFactory(upstreams::request);
        }
    }
}
