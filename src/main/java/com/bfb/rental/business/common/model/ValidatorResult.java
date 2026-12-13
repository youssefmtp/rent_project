package com.bfb.rental.business.common.model;

import java.util.List;

public record ValidatorResult(List<String> errors) {
    public static ValidatorResult ok() { return new ValidatorResult(List.of()); }
    public static ValidatorResult error(String message) { return new ValidatorResult(List.of(message)); }
}
