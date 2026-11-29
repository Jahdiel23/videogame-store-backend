package com.tecnm.merida.videogame_store_backend.security;

import com.tecnm.merida.videogame_store_backend.persistence.crud.ClienteCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Cliente;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.time.Instant;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.profiles.active=test",
    "spring.datasource.url=jdbc:h2:mem:security_tests;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.open-in-view=false",
    "spring.sql.init.mode=never",
    "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
})
class SecurityHttpTest {
    private static final String TEST_KEY = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    @Autowired WebApplicationContext context;
    @Autowired FilterChainProxy securityChain;
    @Autowired ClienteCrudRepository clients;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwt;
    @Autowired AccessDeniedHandler deniedHandler;
    private MockMvc mvc;
    @BeforeEach void prepare() {
        clients.deleteAll();
        Cliente client = new Cliente(); client.setId("2"); client.setNombre("Jahdiel"); client.setApellidos("Tzec");
        client.setCorreoElectronico("jahdiel@example.com"); client.setPassword(encoder.encode("123456"));
        clients.save(client);
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityChain).build();
    }
    private String bearer() { return "Bearer " + jwt.generateToken("2"); }
    @Test void allCatalogsAndPurchasesRejectMissingToken() throws Exception {
        for (String path : new String[]{"/consoles", "/videogames", "/clients", "/purchases", "/saludo"}) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        }
    }
    @Test void malformedTokenIs401() throws Exception {
        mvc.perform(get("/consoles").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
    }
    @Test void expiredTokenIs401() throws Exception {
        String token = Jwts.builder().subject("2").issuedAt(Date.from(Instant.now().minusSeconds(120)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_KEY)), Jwts.SIG.HS256).compact();
        mvc.perform(get("/consoles").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
    }
    @Test void tokenForDeletedClientIs401() throws Exception {
        String token = bearer(); clients.deleteById("2");
        mvc.perform(get("/consoles").header("Authorization", token)).andExpect(status().isUnauthorized());
    }
    @Test void validTokenCanReadProtectedEndpoint() throws Exception {
        mvc.perform(get("/consoles").header("Authorization", bearer())).andExpect(status().isOk());
    }
    @Test void successfulLoginReturnsTokenEvenWithStaleHeader() throws Exception {
        mvc.perform(post("/auth/login").header("Authorization", "Bearer invalid")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correoElectronico\":\"jahdiel@example.com\",\"password\":\"123456\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
    }
    @Test void wrongPasswordIs401AndMissingPasswordIs400() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correoElectronico\":\"jahdiel@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correoElectronico\":\"jahdiel@example.com\"}"))
                .andExpect(status().isBadRequest());
    }
    @Test void invalidJsonIs400() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest());
    }
    @Test void openApiIsPublicAndDeclaresBearerScheme() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Videogame Store API"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/purchases'].post.requestBody.content['application/json'].examples").exists());
    }
    @Test void editingClientWithoutPasswordPreservesHashAndLogin() throws Exception {
        String hash = clients.findById("2").orElseThrow().getPassword();
        mvc.perform(put("/clients/2").header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Jahdiel\",\"apellidos\":\"Tzec\",\"correoElectronico\":\"jahdiel@example.com\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist());
        assertEquals(hash, clients.findById("2").orElseThrow().getPassword());
        assertNotNull(jwt.extractClientId(jwt.generateToken("2")));
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correoElectronico\":\"jahdiel@example.com\",\"password\":\"123456\"}"))
                .andExpect(status().isOk());
    }
    @Test void creatingClientHashesPasswordAndDoesNotExposeIt() throws Exception {
        mvc.perform(post("/clients").header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"new\",\"nombre\":\"Ana\",\"apellidos\":\"Lopez\",\"correoElectronico\":\"ana@example.com\",\"password\":\"Cliente123\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.password").doesNotExist());
        String hash = clients.findById("new").orElseThrow().getPassword();
        assertNotEquals("Cliente123", hash); assertTrue(encoder.matches("Cliente123", hash));
        mvc.perform(get("/clients/new").header("Authorization", bearer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist());
    }
    @Test void authenticatedBadClientDataReturns400InsteadOf500() throws Exception {
        mvc.perform(post("/clients").header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
    @Test void configuredAccessDeniedHandlerReturns403Json() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        deniedHandler.handle(new MockHttpServletRequest(), response, new AccessDeniedException("test"));
        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains("\"status\":403"));
    }
}
