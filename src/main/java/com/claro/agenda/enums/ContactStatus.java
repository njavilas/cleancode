package com.claro.agenda.enums;

import lombok.Getter;

@Getter
public enum ContactStatus {
    ACTIVE("Activo"),
    INACTIVE("Inactivo");
    
    private final String label;
    
    ContactStatus(String label) {
        this.label = label;
    }
    
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    public static ContactStatus fromBoolean(boolean active) {
        return active ? ACTIVE : INACTIVE;
    }
}
