package com.sighosp.service;

import com.sighosp.dto.AuthDtos;
import com.sighosp.entity.TipoDocumento;
import com.sighosp.entity.Usuario;
import com.sighosp.entity.Role;
import com.sighosp.entity.Especialidad;
import com.sighosp.entity.PerfilMedico;
import com.sighosp.repository.UsuarioRepository;
import com.sighosp.repository.PerfilMedicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de usuario: registro, carga por correo y perfil.
 * Sprint 1 – F-02, UserDetailsService para Spring Security.
 */
@Service
public class UsuarioService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PerfilMedicoRepository perfilMedicoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          PerfilMedicoRepository perfilMedicoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.perfilMedicoRepository = perfilMedicoRepository;
    }

    /**
     * Spring Security llama a este método con el username (= correo).
     * F-01: Login con validación.
     */
    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado con correo: " + correo));
    }

    /**
     * Registra un nuevo usuario.
     * F-02: Registro de nuevo usuario.
     * Valida que el correo y el documento no estén previamente registrados.
     */
    @Transactional
    public Usuario registrarUsuario(AuthDtos.RegistroRequest dto) {
        // Validar correo único
        if (usuarioRepository.existsByCorreo(dto.getCorreo())) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario registrado con el correo: " + dto.getCorreo());
        }

        // Validar documento único
        if (usuarioRepository.existsByNumeroDocumento(dto.getNumeroDocumento())) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario registrado con el documento: " + dto.getNumeroDocumento());
        }

        Usuario usuario = Usuario.builder()
                .nombreCompleto(dto.getNombreCompleto())
                .tipoDocumento(dto.getTipoDocumento() != null
                        ? dto.getTipoDocumento() : TipoDocumento.CC)
                .numeroDocumento(dto.getNumeroDocumento())
                .correo(dto.getCorreo().toLowerCase().trim())
                .telefono(dto.getTelefono())
                .rol(dto.getRol())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Usuario registrado: {} con rol: {}", guardado.getCorreo(), guardado.getRol());

        // Si el nuevo usuario es MEDICO, crear automáticamente su Perfil Médico
        // para que aparezca en la lista de médicos disponibles al agendar citas.
        if (guardado.getRol() == Role.MEDICO) {
            Especialidad especialidad = dto.getEspecialidad() != null
                    ? dto.getEspecialidad() : Especialidad.MEDICINA_GENERAL;

            PerfilMedico perfil = new PerfilMedico();
            perfil.setUsuario(guardado);
            perfil.setEspecialidad(especialidad);
            perfil.setDuracionCitaMin(30);
            perfil.setAceptaTelemedicina(true);
            perfilMedicoRepository.save(perfil);
            log.info("PerfilMedico creado para {} con especialidad {}", guardado.getCorreo(), especialidad);
        }

        return guardado;
    }

    /** Obtiene el perfil público de un usuario por ID. */
    @Transactional(readOnly = true)
    public Usuario obtenerPerfil(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
    }

    /** Obtiene el perfil por correo. */
    @Transactional(readOnly = true)
    public Usuario obtenerPerfilPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + correo));
    }

    /**
     * Sprint 5 – F-36: Actualiza nombre y teléfono del perfil.
     * Responsabilidad de UsuarioService, no de FacturacionService.
     */
    @Transactional
    public Usuario actualizarDatosPerfil(Long usuarioId, String nombreCompleto, String telefono) {
        Usuario u = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));
        if (nombreCompleto != null && !nombreCompleto.isBlank()) {
            u.setNombreCompleto(nombreCompleto.trim());
        }
        if (telefono != null) {
            u.setTelefono(telefono.trim());
        }
        return usuarioRepository.save(u);
    }

    /**
     * Sprint 5 – F-36: Cambia la contraseña del usuario.
     * Separado de actualizarDatosPerfil para poder auditarlo de forma independiente.
     *
     * @throws IllegalArgumentException si la contraseña tiene menos de 6 caracteres.
     */
    @Transactional
    public void cambiarContrasena(Long usuarioId, String nuevaContrasena) {
        if (nuevaContrasena == null || nuevaContrasena.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        Usuario u = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));
        u.setPasswordHash(passwordEncoder.encode(nuevaContrasena));
        usuarioRepository.save(u);
        log.info("Contraseña actualizada para usuario id={}", usuarioId);
    }
}
