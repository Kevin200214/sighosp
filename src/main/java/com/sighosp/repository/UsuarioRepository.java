package com.sighosp.repository;

import com.sighosp.entity.Role;
import com.sighosp.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad Usuario.
 * Sprint 1 – F-01, F-02, F-03
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Buscar por correo (username para Spring Security) */
    Optional<Usuario> findByCorreo(String correo);

    /** Verificar si ya existe un correo registrado */
    boolean existsByCorreo(String correo);

    /** Verificar si ya existe un número de documento registrado */
    boolean existsByNumeroDocumento(String numeroDocumento);

    /** Contar usuarios activos por rol (útil para estadísticas del dashboard admin) */
    long countByRolAndActivoTrue(Role rol);

    /** Buscar pacientes por nombre (búsqueda parcial, insensible a mayúsculas) – Sprint 4 */
    java.util.List<Usuario> findByRolAndNombreCompletoContainingIgnoreCaseAndActivoTrue(
            Role rol, String nombre);

    /** Buscar pacientes por número de documento – Sprint 4 */
    java.util.List<Usuario> findByRolAndNumeroDocumentoContaining(Role rol, String documento);

    /** Listar todos los pacientes activos – Sprint 4 */
    java.util.List<Usuario> findByRolAndActivoTrue(Role rol);
}
