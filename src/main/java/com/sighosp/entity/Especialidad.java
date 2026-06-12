package com.sighosp.entity;

/**
 * Especialidades médicas disponibles en SIGHOSP.
 * Sprint 2 – F-08: El paciente filtra médicos por especialidad.
 */
public enum Especialidad {
    MEDICINA_GENERAL("Medicina General"),
    PEDIATRIA("Pediatría"),
    GINECOLOGIA("Ginecología y Obstetricia"),
    CARDIOLOGIA("Cardiología"),
    DERMATOLOGIA("Dermatología"),
    ORTOPEDIA("Ortopedia y Traumatología"),
    NEUROLOGIA("Neurología"),
    PSIQUIATRIA("Psiquiatría"),
    OFTALMOLOGIA("Oftalmología"),
    OTORRINOLARINGOLOGIA("Otorrinolaringología"),
    UROLOGIA("Urología"),
    ENDOCRINOLOGIA("Endocrinología"),
    ONCOLOGIA("Oncología"),
    NEUMOLOGIA("Neumología"),
    GASTROENTEROLOGIA("Gastroenterología");

    private final String nombre;

    Especialidad(String nombre) { this.nombre = nombre; }
    public String getNombre() { return nombre; }
}
