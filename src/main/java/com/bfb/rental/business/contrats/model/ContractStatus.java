package com.bfb.rental.business.contrats.model;

public enum ContractStatus {
    EN_ATTENTE, EN_COURS, TERMINE, EN_RETARD, ANNULE;

    public boolean canTransitionTo(ContractStatus target) {
        return switch (this) {
            case EN_ATTENTE -> target == EN_COURS || target == ANNULE;
            case EN_COURS -> target == EN_RETARD || target == TERMINE;
            case EN_RETARD -> target == TERMINE;
            case TERMINE, ANNULE -> false;
        };
    }
}