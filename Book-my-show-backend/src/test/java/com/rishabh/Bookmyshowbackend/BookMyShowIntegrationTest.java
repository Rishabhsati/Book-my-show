package com.rishabh.Bookmyshowbackend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rishabh.Bookmyshowbackend.Enums.*;
import com.rishabh.Bookmyshowbackend.Models.User;
import com.rishabh.Bookmyshowbackend.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookMyShowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setupAdmin() throws Exception {
        if (userRepository.findByEmailIdIgnoreCase("admin-it@bookmyshow.com").isEmpty()) {
            userRepository.save(User.builder()
                    .name("Test Admin")
                    .emailId("admin-it@bookmyshow.com")
                    .mobNo("9000000001")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .status(AccountStatus.ACTIVE)
                    .build());
        }
        adminToken = loginAndGetAccessToken("admin-it@bookmyshow.com", "Admin@123");
    }

    @Test
    void fullEndToEndBookingAndRbacFlow() throws Exception {
        // 1. Self-registration as ADMIN is rejected
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Hacker",
                                "emailId", "hacker@test.com",
                                "mobNo", "9111111111",
                                "password", "Secret123",
                                "role", "ADMIN"
                        ))))
                .andExpect(status().isBadRequest());

        // 2. Register normal USER -> immediately active + JWT issued
        MvcResult userRegResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Alice User",
                                "emailId", "alice@test.com",
                                "mobNo", "9222222222",
                                "password", "User@123",
                                "role", "USER"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String userToken = objectMapper.readTree(userRegResult.getResponse().getContentAsString())
                .get("accessToken").asText();

        // 3. Unauthenticated & cross-role RBAC checks
        mockMvc.perform(get("/api/bookings/my")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // 4. Register AGENT -> starts PENDING_APPROVAL and cannot log in yet
        MvcResult agentRegResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Bob Multiplex",
                                "emailId", "bob@pvr.com",
                                "mobNo", "9333333333",
                                "password", "Agent@123",
                                "role", "AGENT"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.status").value("PENDING_APPROVAL"))
                .andReturn();
        int agentId = objectMapper.readTree(agentRegResult.getResponse().getContentAsString())
                .get("user").get("userId").asInt();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "emailId", "bob@pvr.com",
                                "password", "Agent@123"
                        ))))
                .andExpect(status().isUnauthorized());

        // 5. ADMIN approves AGENT
        mockMvc.perform(patch("/api/admin/users/" + agentId + "/status")
                        .param("status", "ACTIVE")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        String agentToken = loginAndGetAccessToken("bob@pvr.com", "Agent@123");

        // 6. ADMIN creates a Movie; AGENT cannot create a Movie
        mockMvc.perform(post("/api/admin/movies")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "movieName", "Unauthorized Movie",
                                "durationMinutes", 120,
                                "rating", 8.0,
                                "releaseDate", LocalDate.now().toString(),
                                "genre", "ACTION",
                                "language", "HINDI"
                        ))))
                .andExpect(status().isForbidden());

        MvcResult movieRes = mockMvc.perform(post("/api/admin/movies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "movieName", "Dune Part Two",
                                "description", "Epic sci-fi sequel",
                                "durationMinutes", 166,
                                "rating", 9.0,
                                "releaseDate", LocalDate.now().toString(),
                                "genre", "SCIFI",
                                "language", "ENGLISH"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        int movieId = objectMapper.readTree(movieRes.getResponse().getContentAsString())
                .get("movieId").asInt();

        // 7. AGENT creates Theater & Screen with Seat Layout (CLASSIC + PREMIUM + RECLINER)
        MvcResult theaterRes = mockMvc.perform(post("/api/agent/theaters")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "PVR IMAX Integration",
                                "city", "Pune",
                                "address", "Koregaon Park, Pune"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        int theaterId = objectMapper.readTree(theaterRes.getResponse().getContentAsString())
                .get("theaterId").asInt();

        MvcResult screenRes = mockMvc.perform(post("/api/agent/theaters/" + theaterId + "/screens")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "IMAX Screen 1",
                                "seatLayout", Map.of(
                                        "seatsPerRow", 5,
                                        "classicRows", 1,
                                        "premiumRows", 1,
                                        "reclinerRows", 1
                                )
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalSeats").value(15))
                .andReturn();
        int screenId = objectMapper.readTree(screenRes.getResponse().getContentAsString())
                .get("screenId").asInt();

        // 8. AGENT schedules a Show & overlapping show is rejected with 409 Conflict
        String showDate = LocalDate.now().plusDays(2).toString();
        MvcResult showRes = mockMvc.perform(post("/api/agent/shows")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "movieId", movieId,
                                "screenId", screenId,
                                "showDate", showDate,
                                "showTime", "18:00:00",
                                "priceClassic", 200,
                                "pricePremium", 350,
                                "priceRecliner", 500
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalSeats").value(15))
                .andReturn();
        int showId = objectMapper.readTree(showRes.getResponse().getContentAsString())
                .get("showId").asInt();

        mockMvc.perform(post("/api/agent/shows")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "movieId", movieId,
                                "screenId", screenId,
                                "showDate", showDate,
                                "showTime", "19:30:00",
                                "priceClassic", 200,
                                "pricePremium", 350,
                                "priceRecliner", 500
                        ))))
                .andExpect(status().isConflict());

        // 9. Public discovery: cities, movies by city, shows by movie, live seat map
        mockMvc.perform(get("/api/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Pune"));

        mockMvc.perform(get("/api/shows/" + showId + "/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows.A.length()").value(5))
                .andExpect(jsonPath("$.rows.B[0].seatType").value("PREMIUM"));

        // 10. USER locks seats B1, B2 (2 x 350 = 700), confirms with START100 coupon (-100) + 5% fee (35) = 635
        MvcResult lockRes = mockMvc.perform(post("/api/bookings/lock")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "showId", showId,
                                "seatNos", List.of("B1", "B2")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.baseAmount").value(700.00))
                .andReturn();
        String ticketId = objectMapper.readTree(lockRes.getResponse().getContentAsString())
                .get("ticketId").asText();

        mockMvc.perform(post("/api/bookings/" + ticketId + "/confirm")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "paymentMethod", "UPI",
                                "couponCode", "START100"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.discountAmount").value(100.00))
                .andExpect(jsonPath("$.totalAmountPaid").value(635.00))
                .andExpect(jsonPath("$.payment.status").value("SUCCESS"));

        // Verify seats B1, B2 are now BOOKED on seat map
        MvcResult seatMapAfterBook = mockMvc.perform(get("/api/shows/" + showId + "/seats")).andReturn();
        JsonNode rowB = objectMapper.readTree(seatMapAfterBook.getResponse().getContentAsString())
                .get("rows").get("B");
        assertThat(rowB.get(0).get("status").asText()).isEqualTo("BOOKED");
        assertThat(rowB.get(1).get("status").asText()).isEqualTo("BOOKED");

        // 11. AGENT & ADMIN dashboards reflect booking
        mockMvc.perform(get("/api/agent/dashboard")
                        .header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmedBookingsCount").value(1))
                .andExpect(jsonPath("$.totalRevenue").value(635.00));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmedBookings").value(1));

        // 12. USER cancels ticket -> REFUNDED & seats return to AVAILABLE
        mockMvc.perform(post("/api/bookings/" + ticketId + "/cancel")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.payment.status").value("REFUNDED"));

        MvcResult seatMapAfterCancel = mockMvc.perform(get("/api/shows/" + showId + "/seats")).andReturn();
        JsonNode rowBAfter = objectMapper.readTree(seatMapAfterCancel.getResponse().getContentAsString())
                .get("rows").get("B");
        assertThat(rowBAfter.get(0).get("status").asText()).isEqualTo("AVAILABLE");
    }

    private String loginAndGetAccessToken(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "emailId", email,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }
}
