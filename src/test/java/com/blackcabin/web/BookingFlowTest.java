package com.blackcabin.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.BookingStatus;
import com.blackcabin.repository.BookingRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookingFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void createsHoldsAndConfirmsABookingThroughTheFakeGateway() throws Exception {
        LocalDate checkIn = LocalDate.now().plusDays(20);
        LocalDate checkOut = checkIn.plusDays(2);

        MvcResult created = mvc.perform(post("/book").with(csrf())
                        .param("checkIn", checkIn.toString())
                        .param("checkOut", checkOut.toString())
                        .param("guests", "2")
                        .param("name", "Test Guest")
                        .param("phone", "0917 000 0000")
                        .param("email", "guest@example.invalid")
                        .param("paymentProvider", "FAKE")
                        .param("agree", "on"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String location = created.getResponse().getRedirectedUrl();
        assertThat(location).contains("/checkout/fake/BC-");
        String ref = location.substring(location.lastIndexOf('/') + 1);

        Booking pending = bookingRepository.findByRef(ref).orElseThrow();
        assertThat(pending.getStatus()).isEqualTo(BookingStatus.PENDING);

        mvc.perform(post("/checkout/fake/" + ref).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/success/" + ref));

        mvc.perform(get("/success/" + ref)).andExpect(status().isOk());

        Booking confirmed = bookingRepository.findByRef(ref).orElseThrow();
        assertThat(confirmed.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void rejectsOverlappingBooking() throws Exception {
        LocalDate checkIn = LocalDate.now().plusDays(30);
        LocalDate checkOut = checkIn.plusDays(3);

        mvc.perform(post("/book").with(csrf())
                        .param("checkIn", checkIn.toString())
                        .param("checkOut", checkOut.toString())
                        .param("guests", "2")
                        .param("name", "First Guest")
                        .param("phone", "0917 000 0001")
                        .param("email", "first@example.invalid")
                        .param("paymentProvider", "FAKE")
                        .param("agree", "on"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/book").with(csrf())
                        .param("checkIn", checkIn.plusDays(1).toString())
                        .param("checkOut", checkOut.plusDays(1).toString())
                        .param("guests", "2")
                        .param("name", "Second Guest")
                        .param("phone", "0917 000 0002")
                        .param("email", "second@example.invalid")
                        .param("paymentProvider", "FAKE")
                        .param("agree", "on"))
                .andExpect(status().isOk())
                .andExpect(view().name("book"));

        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void rejectsWebhookWithMissingSignature() throws Exception {
        mvc.perform(post("/api/webhooks/paymongo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":{\"id\":\"evt_1\"}}"))
                .andExpect(status().isBadRequest());
    }
}
