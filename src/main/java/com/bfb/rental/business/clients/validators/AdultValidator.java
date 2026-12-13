package com.bfb.rental.business.clients.validators;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.model.ValidatorResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class AdultValidator implements ClientValidator {
    private final Clock clock;

    public ValidatorResult validate(Client client) {
        return client.getBirthDate().isAfter(LocalDate.now(clock).minusYears(18))
                ? ValidatorResult.error("Le client doit être majeur")
                : ValidatorResult.ok();
    }
}
