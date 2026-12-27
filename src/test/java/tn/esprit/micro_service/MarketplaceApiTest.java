package tn.esprit.micro_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.json.JsonMapper;

/** The whole API against a real MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(MarketplaceApiTest.Database.class)
class MarketplaceApiTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Database {
        @Bean
        @ServiceConnection
        MySQLContainer mysql() {
            return new MySQLContainer("mysql:8.4");
        }
    }

    @Autowired MockMvc mvc;
    final JsonMapper json = JsonMapper.shared();

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long created(String url, String body) throws Exception {
        var response = send(post(url), body).andExpect(status().isCreated()).andReturn().getResponse();
        return json.readTree(response.getContentAsString()).get("id").asLong();
    }

    private static String unique(String prefix) {
        return prefix + " " + UUID.randomUUID().toString().substring(0, 8);
    }

    private long category() throws Exception {
        return created("/api/categories", "{\"name\":\"%s\"}".formatted(unique("Design")));
    }

    private long service(long category, String price) throws Exception {
        return created("/api/services", """
                {"categoryId":%d,"title":"Logo","description":"A logo","price":%s,"durationDays":3}
                """.formatted(category, price));
    }

    private long member() throws Exception {
        return created("/api/members", "{\"name\":\"Nour\",\"email\":\"%s@example.com\"}".formatted(UUID.randomUUID()));
    }

    private long order(long member, long service) throws Exception {
        return created("/api/orders", "{\"memberId\":%d,\"serviceId\":%d}".formatted(member, service));
    }

    private ResultActions move(long order, String to) throws Exception {
        return send(patch("/api/orders/{id}/status", order), "{\"status\":\"%s\"}".formatted(to));
    }

    @Test
    void anOrderKeepsThePriceItWasPlacedAt() throws Exception {
        long category = category();
        long service = service(category, "100.00");
        long order = order(member(), service);
        send(put("/api/services/{id}", service), """
                {"categoryId":%d,"title":"Logo","description":"A logo","price":250,"durationDays":3}
                """.formatted(category)).andExpect(status().isOk()).andExpect(jsonPath("$.price").value(250.0));
        mvc.perform(get("/api/orders/{id}", order)).andExpect(jsonPath("$.price").value(100.0));
    }

    @Test
    void ordersFollowTheirStatusRules() throws Exception {
        long order = order(member(), service(category(), "10"));
        move(order, "COMPLETED").andExpect(status().isConflict());
        move(order, "ACCEPTED").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACCEPTED"));
        move(order, "COMPLETED").andExpect(status().isOk());
        move(order, "CANCELLED").andExpect(status().isConflict());
    }

    @Test
    void onlyACompletedOrderIsReviewedAndOnlyOnce() throws Exception {
        long category = category();
        long service = service(category, "10");
        long order = order(member(), service);
        send(post("/api/orders/{id}/review", order), "{\"rating\":5}").andExpect(status().isConflict());
        move(order, "ACCEPTED");
        move(order, "COMPLETED");
        send(post("/api/orders/{id}/review", order), "{\"rating\":6}").andExpect(status().isBadRequest());
        send(post("/api/orders/{id}/review", order), "{\"rating\":4,\"comment\":\"Good\"}")
                .andExpect(status().isCreated());
        send(post("/api/orders/{id}/review", order), "{\"rating\":1}").andExpect(status().isConflict());

        mvc.perform(get("/api/reviews").param("serviceId", "" + service)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/categories/{id}", category)).andExpect(jsonPath("$.averageRating").value(4.0))
                .andExpect(jsonPath("$.services").value(1));
    }

    @Test
    void renewingASubscriptionAddsToTheTimeLeft() throws Exception {
        long member = member();
        send(put("/api/members/{id}/subscription", member), "{\"type\":\"MONTHLY\"}")
                .andExpect(jsonPath("$.subscription.expiresOn").value(LocalDate.now().plusMonths(1).toString()));
        send(put("/api/members/{id}/subscription", member), "{\"type\":\"QUARTERLY\"}")
                .andExpect(jsonPath("$.subscription.expiresOn")
                        .value(LocalDate.now().plusMonths(1).plusMonths(3).toString()));
    }

    @Test
    void complaintsMoveForwardOnly() throws Exception {
        long member = member();
        long complaint = created("/api/complaints",
                "{\"memberId\":%d,\"subject\":\"Late\",\"description\":\"Not delivered\"}".formatted(member));
        send(patch("/api/complaints/{id}/status", complaint), "{\"status\":\"CLOSED\"}").andExpect(status().isOk());
        send(patch("/api/complaints/{id}/status", complaint), "{\"status\":\"OPEN\"}").andExpect(status().isConflict());
    }

    @Test
    void aComplaintCannotPointAtSomeoneElsesOrder() throws Exception {
        long order = order(member(), service(category(), "10"));
        send(post("/api/complaints"), "{\"memberId\":%d,\"orderId\":%d,\"subject\":\"x\",\"description\":\"y\"}"
                .formatted(member(), order)).andExpect(status().isBadRequest());
    }

    @Test
    void badInputAndMissingThingsSayWhatIsWrong() throws Exception {
        send(post("/api/categories"), "{\"name\":\" \"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
        mvc.perform(get("/api/services/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No service 999999"));
        String name = unique("Music");
        created("/api/categories", "{\"name\":\"%s\"}".formatted(name));
        send(post("/api/categories"), "{\"name\":\"%s\"}".formatted(name)).andExpect(status().isConflict());
    }

    @Test
    void somethingInUseCannotBeDeleted() throws Exception {
        long category = category();
        long service = service(category, "10");
        mvc.perform(delete("/api/categories/{id}", category)).andExpect(status().isConflict());
        order(member(), service);
        mvc.perform(delete("/api/services/{id}", service)).andExpect(status().isConflict());
    }
}
