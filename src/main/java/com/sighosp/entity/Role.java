package com.sighosp.entity;

/**
 * Roles del sistema SIGHOSP (RBAC).
 * Cada rol determina el dashboard y el menú lateral que se mostrará al usuario.
 *
 * Sprint 1 – F-03: Autenticación con roles (RBAC)
 */
public enum Role {
    PACIENTE,
    MEDICO,
    ENFERMERO,
    ADMINISTRATIVO,
    FARMACEUTICO,
    LABORATORISTA,
    AUDITOR_MEDICO,
    ADMINISTRADOR
}
