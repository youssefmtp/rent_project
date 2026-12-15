package com.bfb.rental.business.common;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CommonTest {
    @Test
    void businessRuleExceptionJoinsItsErrors() {
        assertEquals("A ; B", new BusinessRuleException(List.of("A", "B")).getMessage());
    }

    @Test
    void notFoundKeepsItsMessage() {
        assertEquals("Introuvable", new ResourceNotFoundException("Introuvable").getMessage());
    }
}
