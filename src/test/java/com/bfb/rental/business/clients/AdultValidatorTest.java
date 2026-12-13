package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.clients.validators.AdultValidator;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class AdultValidatorTest {
    private final AdultValidator validator = new AdultValidator(
            Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC));

    @Test
    void acceptsEighteenthBirthday() {
        Client client = Client.builder().birthDate(LocalDate.of(2008, 12, 13)).build();
        assertTrue(validator.validate(client).errors().isEmpty());
    }

    @Test
    void rejectsMinor() {
        Client client = Client.builder().birthDate(LocalDate.of(2008, 12, 14)).build();
        assertFalse(validator.validate(client).errors().isEmpty());
    }
}
