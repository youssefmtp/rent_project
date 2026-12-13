package com.bfb.rental.business.common.exceptions;

import java.util.List;

public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(List<String> errors) { super(String.join(" ; ", errors)); }
    public BusinessRuleException(String error) { super(error); }
}
