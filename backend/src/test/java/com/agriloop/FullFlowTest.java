package com.agriloop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test of the whole business flow against an in-memory H2 database (MySQL mode):
 * register -> admin verify -> list waste -> request -> counter -> accept -> pickup -> OTP -> transaction -> review.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FullFlowTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper om;

    private JsonNode call(MockHttpServletRequestBuilder rb, String token, Object body, int expected) throws Exception {
        if (token != null) rb.header("Authorization", "Bearer " + token);
        if (body != null) rb.contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(body));
        String res = mvc.perform(rb).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
        return res == null || res.isBlank() ? om.createObjectNode() : om.readTree(res);
    }

    private JsonNode post(String url, String token, Object body, int expected) throws Exception {
        return call(MockMvcRequestBuilders.post(url), token, body == null ? Map.of() : body, expected);
    }

    private JsonNode get(String url, String token, int expected) throws Exception {
        return call(MockMvcRequestBuilders.get(url), token, null, expected);
    }

    private JsonNode put(String url, String token, int expected) throws Exception {
        return call(MockMvcRequestBuilders.put(url), token, null, expected);
    }

    private Map<String, Object> m(Object... kv) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) map.put((String) kv[i], kv[i + 1]);
        return map;
    }

    @Test
    void completeTradeFlow() throws Exception {
        // ---- register farmer + industry ----
        JsonNode f = post("/api/auth/register", null, m("name", "Test Farmer", "email", "f1@test.com",
                "password", "secret1", "role", "FARMER", "phone", "9000000001", "city", "Karnal",
                "state", "Haryana", "latitude", 29.6857, "longitude", 76.9905), 200);
        String farmerToken = f.get("token").asText();
        long farmerId = f.get("user").get("id").asLong();
        assertFalse(f.get("user").has("password"), "password must never be returned");

        JsonNode i = post("/api/auth/register", null, m("name", "Test Industry", "email", "i1@test.com",
                "password", "secret1", "role", "INDUSTRY", "companyName", "BioFuel Co", "phone", "9000000002",
                "city", "Panipat", "state", "Haryana", "latitude", 29.3909, "longitude", 76.9635,
                "interestedTypes", "RICE_STRAW"), 200);
        String indToken = i.get("token").asText();
        long indId = i.get("user").get("id").asLong();

        // duplicate email + admin self registration are rejected
        post("/api/auth/register", null, m("name", "X", "email", "f1@test.com", "password", "secret1", "role", "FARMER"), 400);
        post("/api/auth/register", null, m("name", "X", "email", "adm@test.com", "password", "secret1", "role", "ADMIN"), 400);
        post("/api/auth/login", null, m("email", "f1@test.com", "password", "wrong"), 401);

        // ---- security rules ----
        get("/api/listings", null, 401);                       // no token
        get("/api/admin/users", farmerToken, 403);             // wrong role

        // unverified farmer cannot list
        Map<String, Object> listingBody = m("wasteType", "RICE_STRAW", "title", "Rice straw 500kg",
                "description", "dry", "quantityKg", 500, "pricePerKg", 3.0);
        post("/api/listings", farmerToken, listingBody, 403);

        // ---- admin verifies both ----
        String adminToken = post("/api/auth/login", null, m("email", "admin@agriloop.com", "password", "admin123"), 200)
                .get("token").asText();
        assertEquals(2, get("/api/admin/users?verified=false", adminToken, 200).size());
        put("/api/admin/users/" + farmerId + "/verified?value=true", adminToken, 200);
        put("/api/admin/users/" + indId + "/verified?value=true", adminToken, 200);

        // ---- farmer lists waste; industry is notified (smart match) ----
        JsonNode listing = post("/api/listings", farmerToken, listingBody, 200);
        long listingId = listing.get("id").asLong();
        assertEquals(500.0, listing.get("quantityKg").asDouble());
        assertTrue(get("/api/notifications", indToken, 200).toString().contains("New match"));

        // industry sees it with distance + transport cost
        JsonNode found = get("/api/listings?type=RICE_STRAW&sort=distance", indToken, 200);
        assertEquals(1, found.size());
        assertTrue(found.get(0).get("distanceKm").asDouble() > 0);
        assertTrue(found.get(0).get("transportCost").asDouble() >= 300);
        assertEquals(0, get("/api/listings?type=WHEAT_STRAW", indToken, 200).size());

        // price suggestion + validation
        assertTrue(get("/api/insights/price?type=RICE_STRAW&quantityKg=500", indToken, 200).get("suggestedPrice").asDouble() > 0);
        post("/api/requests", indToken, m("listingId", listingId, "quantityKg", 900, "offeredPricePerKg", 2.8), 400); // too much

        // ---- request -> counter -> accept counter ----
        JsonNode req = post("/api/requests", indToken, m("listingId", listingId, "quantityKg", 200,
                "offeredPricePerKg", 2.8, "message", "Need for biofuel"), 200);
        long reqId = req.get("id").asLong();
        assertEquals("PENDING", req.get("status").asText());
        assertTrue(req.get("farmerPhone").isNull(), "phone hidden before acceptance");
        post("/api/requests", indToken, m("listingId", listingId, "quantityKg", 50, "offeredPricePerKg", 2.8), 400); // duplicate open

        JsonNode countered = post("/api/requests/" + reqId + "/counter", farmerToken, m("pricePerKg", 3.0), 200);
        assertEquals("COUNTERED", countered.get("status").asText());
        post("/api/requests/" + reqId + "/accept", farmerToken, null, 400); // no longer pending

        JsonNode accepted = post("/api/requests/" + reqId + "/accept-counter", indToken, null, 200);
        assertEquals("ACCEPTED", accepted.get("status").asText());
        assertEquals(3.0, accepted.get("agreedPricePerKg").asDouble());
        assertEquals("9000000001", accepted.get("farmerPhone").asText());
        assertEquals(300.0, get("/api/listings/" + listingId, indToken, 200).get("quantityKg").asDouble());

        // ---- pickup + OTP ----
        post("/api/requests/" + reqId + "/pickup", indToken, m("scheduledDate", LocalDate.now().minusDays(1).toString(),
                "timeSlot", "10-12", "vehicleType", "Truck", "paymentMethod", "UPI"), 400); // past date
        post("/api/requests/" + reqId + "/pickup", indToken, m("scheduledDate", LocalDate.now().plusDays(1).toString(),
                "timeSlot", "10-12", "vehicleType", "Truck", "vehicleNumber", "HR01AB1234", "paymentMethod", "UPI"), 200);

        JsonNode farmerView = get("/api/requests/incoming", farmerToken, 200).get(0);
        String otp = farmerView.get("otp").asText();
        assertEquals(6, otp.length());
        assertTrue(get("/api/requests/outgoing", indToken, 200).get(0).get("otp").isNull(), "industry must not see OTP");

        post("/api/requests/" + reqId + "/confirm-pickup", indToken, m("otp", "000000".equals(otp) ? "111111" : "000000"), 400);
        JsonNode done = post("/api/requests/" + reqId + "/confirm-pickup", indToken, m("otp", otp), 200);
        assertEquals("COMPLETED", done.get("status").asText());

        // ---- transaction, carbon tracker, dashboard ----
        JsonNode tx = get("/api/transactions", farmerToken, 200);
        assertEquals(1, tx.size());
        assertEquals(600.0, tx.get(0).get("totalAmount").asDouble(), 0.001);   // 200 kg x Rs 3
        assertEquals(292.0, tx.get(0).get("co2SavedKg").asDouble(), 0.001);    // 200 kg x 1.46
        JsonNode dash = get("/api/dashboard", farmerToken, 200);
        assertEquals(600.0, dash.get("totalEarned").asDouble(), 0.001);
        assertEquals("Green Farmer", dash.get("greenLevel").asText());

        // ---- reviews ----
        post("/api/requests/" + reqId + "/review", indToken, m("rating", 5, "reviewText", "Great farmer"), 200);
        post("/api/requests/" + reqId + "/review", indToken, m("rating", 4), 400);           // duplicate
        post("/api/requests/" + reqId + "/review", farmerToken, m("rating", 9), 400);        // invalid rating
        assertEquals(5.0, get("/api/listings/" + listingId, indToken, 200).get("farmerRating").asDouble());

        // ---- admin analytics ----
        JsonNode an = get("/api/admin/analytics", adminToken, 200);
        assertEquals(200.0, an.get("totalKgSold").asDouble(), 0.001);
        assertEquals(1, an.get("completedDeals").asInt());
        assertEquals(1, get("/api/admin/transactions", adminToken, 200).size());

        // public stats (no token)
        assertEquals(1, get("/api/public/stats", null, 200).get("deals").asInt());
        assertTrue(get("/api/public/waste-types", null, 200).size() >= 9);

        // blocked users cannot log in
        put("/api/admin/users/" + indId + "/blocked?value=true", adminToken, 200);
        post("/api/auth/login", null, m("email", "i1@test.com", "password", "secret1"), 403);
    }
}
