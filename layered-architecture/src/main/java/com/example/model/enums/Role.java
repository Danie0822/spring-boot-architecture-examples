package com.example.model.enums;

/**
 * Roles usados por la capa de seguridad (Spring Security).
 * ADMIN escribe (POST/PUT/DELETE), CLIENT solo lee (GET).
 */
public enum Role {
    ADMIN,
    CLIENT
}
