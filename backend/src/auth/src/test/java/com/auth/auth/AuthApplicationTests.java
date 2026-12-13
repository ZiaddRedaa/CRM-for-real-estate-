package com.auth.auth;

import com.auth.auth.dto.CreateUserRequest;
import com.auth.auth.entity.Role;
import com.auth.auth.repo.UserRepository;
import com.auth.auth.service.AdminService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auth-tests;MODE=MSSQLServer;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "auth.bootstrap-admin.enabled=true",
    "auth.bootstrap-admin.name=First Admin",
    "auth.bootstrap-admin.email=first.admin@example.test",
    "auth.bootstrap-admin.phone=01012345678",
    "auth.bootstrap-admin.password=test-password-only"
})
@AutoConfigureMockMvc
class AuthApplicationTests {
    private static final String ADMIN_EMAIL = "first.admin@example.test";
    private static final String PASSWORD = "test-password-only";
    private static final String LOGIN = "/api/auth/login";
    private static final String USERS = "/api/admin/users";

    @TempDir
    static Path keys;

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired AdminService adminService;

    @BeforeAll
    static void generateKeys() throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        var keyPair = generator.generateKeyPair();
        writeKey("public.pem", "PUBLIC KEY", keyPair.getPublic().getEncoded());
        writeKey("private.pem", "PRIVATE KEY", keyPair.getPrivate().getEncoded());
    }

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry properties) {
        properties.add("jwt.public-key", () -> keys.resolve("public.pem").toUri().toString());
        properties.add("jwt.private-key", () -> keys.resolve("private.pem").toUri().toString());
    }

    @Test
    void bootstrapCreatesAnAdminWhoCanLogInAndUseTheToken() throws Exception {
        var admin = users.findByEmail(ADMIN_EMAIL).orElseThrow();
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(encoder.matches(PASSWORD, admin.getPassword())).isTrue();

        adminService.bootstrapFirstAdmin(new CreateUserRequest(
            "Second Bootstrap", "second.bootstrap@example.test", "01012345678", PASSWORD, Role.ADMIN));
        assertThat(users.findByEmail("second.bootstrap@example.test")).isEmpty();

        String token = loginToken("FIRST.ADMIN@EXAMPLE.TEST");
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
            .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void adminCanCreateAnActiveAccountThatCanLogIn(Role role) throws Exception {
        String email = role.name() + "@example.test";
        String normalizedEmail = email.toLowerCase(java.util.Locale.ROOT);
        long creatorId = users.findByEmail(ADMIN_EMAIL).orElseThrow().getId();

        create(USERS, loginToken(ADMIN_EMAIL), email, role.name())
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value(normalizedEmail))
            .andExpect(jsonPath("$.role").value(role.name()))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.createdBy").value((int) creatorId))
            .andExpect(jsonPath("$.password").doesNotExist());

        var user = users.findByEmail(normalizedEmail).orElseThrow();
        assertThat(user.getPassword()).isNotEqualTo(PASSWORD);
        assertThat(encoder.matches(PASSWORD, user.getPassword())).isTrue();

        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, bearer(loginToken(email))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value(role.name()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/admin/users", "/admin/users"})
    void onlyAdminsCanCreateAccountsOnEitherPath(String path) throws Exception {
        create(path, null, "unauthorized@example.test", "ADMIN").andExpect(status().isUnauthorized());

        String admin = loginToken(ADMIN_EMAIL);
        String email = path.equals(USERS) ? "api.agent@example.test" : "legacy.agent@example.test";
        create(path, admin, email, "AGENT").andExpect(status().isCreated());

        create(path, loginToken(email), "unauthorized@example.test", "ADMIN").andExpect(status().isForbidden());
        assertThat(users.findByEmail("unauthorized@example.test")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/register", "/register/client", "/register/organizer"})
    void publicRegistrationRoutesAreGone(String path) throws Exception {
        String email = "self.signup@example.test";
        create("/api/auth" + path, null, email, "AGENT").andExpect(status().isUnauthorized());
        create("/api/auth" + path, loginToken(ADMIN_EMAIL), email, "AGENT").andExpect(status().isNotFound());
        assertThat(users.findByEmail(email)).isEmpty();
    }

    @Test
    void createRejectsDuplicateEmailAndInvalidRole() throws Exception {
        String admin = loginToken(ADMIN_EMAIL);
        create(USERS, admin, "FIRST.ADMIN@EXAMPLE.TEST", "AGENT").andExpect(status().isConflict());
        create(USERS, admin, "invalid.role@example.test", "UNKNOWN").andExpect(status().isBadRequest());
        create(USERS, admin, "missing.role@example.test", null).andExpect(status().isBadRequest());
    }

    @Test
    void loginRejectsWrongPasswordUnknownEmailAndInactiveAccount() throws Exception {
        mvc.perform(loginRequest(ADMIN_EMAIL, "wrong-password")).andExpect(status().isUnauthorized());
        mvc.perform(loginRequest("unknown@example.test", PASSWORD)).andExpect(status().isUnauthorized());

        String admin = loginToken(ADMIN_EMAIL);
        String email = "inactive@example.test";
        String created = create(USERS, admin, email, "AGENT")
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int userId = JsonPath.read(created, "$.id");
        String token = loginToken(email);

        mvc.perform(patch(USERS + "/{id}/status", userId)
                .header(HttpHeaders.AUTHORIZATION, bearer(admin)).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"status":"REJECTED"}
                    """))
            .andExpect(status().isOk());

        mvc.perform(loginRequest(email, PASSWORD)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRateLimitReturnsRetryAfter() throws Exception {
        for (int attempt = 0; attempt < 30; attempt++) {
            mvc.perform(loginRequest("unknown@example.test", "password")
                    .with(request -> {
                        request.setRemoteAddr("192.0.2.1");
                        return request;
                    }))
                .andExpect(status().isUnauthorized());
        }
        mvc.perform(loginRequest(ADMIN_EMAIL, PASSWORD).with(request -> {
                request.setRemoteAddr("192.0.2.1");
                return request;
            }))
            .andExpect(status().isTooManyRequests())
            .andExpect(header().string(HttpHeaders.RETRY_AFTER, "60"));
    }

    private String loginToken(String email) throws Exception {
        String response = mvc.perform(loginRequest(email, PASSWORD))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").value(900))
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.accessToken");
    }

    private MockHttpServletRequestBuilder loginRequest(String email, String password) {
        return post(LOGIN).contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"%s","password":"%s"}
                """.formatted(email, password));
    }

    private ResultActions create(String path, String token, String email, String role) throws Exception {
        String roleJson = role == null ? "null" : "\"" + role + "\"";
        var request = post(path).contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Test Account","email":"%s","phone":"01012345678","password":"%s","role":%s}
                """.formatted(email, PASSWORD, roleJson));
        if (token != null) {
            request.header(HttpHeaders.AUTHORIZATION, bearer(token));
        }
        return mvc.perform(request);
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static void writeKey(String filename, String type, byte[] encoded) throws Exception {
        String value = Base64.getMimeEncoder().encodeToString(encoded);
        Files.writeString(keys.resolve(filename), "-----BEGIN " + type + "-----\n"
            + value + "\n-----END " + type + "-----\n");
    }
}
