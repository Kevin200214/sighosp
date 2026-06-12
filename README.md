# SIGHOSP – ClinicalCare S.A.S.
## Sprint 1: Autenticación, Estructura Base y Panel de Inicio

**Autores:** Kevin Alberto Calderón Gómez – Danna Yineth Vásquez  
**UTS Bucaramanga – Tecnología en Sistemas Informáticos – 2026**

---

## Cómo importar en Spring Tools Suite (STS)

### Opción A – Import desde carpeta (recomendado)
1. Abre **Spring Tools Suite 4**
2. `File → Import → Maven → Existing Maven Projects`
3. Selecciona la carpeta `sighosp-sprint1/`
4. Haz clic en **Finish**
5. Espera a que Maven descargue las dependencias
6. Clic derecho en el proyecto → `Run As → Spring Boot App`

### Opción B – Crear nuevo proyecto Spring Initializr en STS y copiar fuentes
1. `File → New → Spring Starter Project`
2. Configura:
   - **Group:** `com.sighosp`
   - **Artifact:** `sighosp-clinicalcare`
   - **Java version:** 17
   - **Dependencies:** Spring Web, Spring Security, Spring Data JPA, H2, Validation, Lombok
3. Reemplaza el `pom.xml` con el de este proyecto (para agregar JWT)
4. Copia las clases a `src/main/java/com/sighosp/`

---

## Stack técnico del Sprint 1

| Capa | Tecnología |
|------|-----------|
| Framework | Spring Boot 3.2.5 |
| Seguridad | Spring Security + JWT (jjwt 0.12.5) |
| Persistencia | Spring Data JPA + Hibernate |
| Base de datos | H2 (dev) / PostgreSQL (prod) |
| Validación | Jakarta Bean Validation |
| Java | 17 (LTS) |

---

## Estructura del proyecto

```
sighosp-sprint1/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/sighosp/
    │   │   ├── SighospApplication.java          ← Entry point
    │   │   ├── entity/
    │   │   │   ├── Usuario.java                 ← Entidad + UserDetails
    │   │   │   ├── Role.java                    ← Enum de roles (RBAC)
    │   │   │   └── TipoDocumento.java           ← Enum CC/CE/TI/PP
    │   │   ├── repository/
    │   │   │   └── UsuarioRepository.java       ← Spring Data JPA
    │   │   ├── dto/
    │   │   │   ├── AuthDtos.java                ← Login, Registro, Perfil
    │   │   │   └── DashboardDtos.java           ← Dashboards por rol
    │   │   ├── security/
    │   │   │   ├── JwtService.java              ← Genera/valida JWT
    │   │   │   └── JwtAuthenticationFilter.java ← Filtro por request
    │   │   ├── service/
    │   │   │   ├── UsuarioService.java          ← Registro, UserDetailsService
    │   │   │   └── DashboardService.java        ← Datos dashboards
    │   │   ├── controller/
    │   │   │   ├── AuthController.java          ← /api/auth/*
    │   │   │   └── DashboardController.java     ← /api/dashboard/*
    │   │   └── config/
    │   │       ├── SecurityConfig.java          ← Spring Security + CORS
    │   │       ├── GlobalExceptionHandler.java  ← Manejo centralizado errores
    │   │       └── DataInitializer.java         ← Datos de prueba para demo
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/sighosp/controller/
            └── AuthControllerTest.java          ← Tests Sprint 1
```

---

## API REST – Endpoints del Sprint 1

### Autenticación (pública)

| Método | Endpoint | Descripción | Sprint |
|--------|----------|-------------|--------|
| POST | `/api/auth/login` | Login → JWT + datos usuario | F-01 |
| POST | `/api/auth/registro` | Registro de nuevo usuario | F-02 |
| GET | `/api/auth/roles` | Lista de roles disponibles | F-02 |
| POST | `/api/auth/logout` | Cerrar sesión | Navbar |

### Dashboards (requieren JWT)

| Método | Endpoint | Rol requerido | Sprint |
|--------|----------|---------------|--------|
| GET | `/api/dashboard/paciente` | PACIENTE | F-04 |
| GET | `/api/dashboard/medico` | MEDICO | F-05 |
| GET | `/api/dashboard/enfermero` | ENFERMERO | Base |
| GET | `/api/dashboard/administrativo` | ADMINISTRATIVO / ADMINISTRADOR | Base |

### Perfil (requiere JWT)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/auth/perfil` | Datos del usuario autenticado (Navbar) |

---

## Usuarios de prueba (cargados automáticamente)

| Rol | Correo | Contraseña |
|-----|--------|------------|
| PACIENTE | `paciente@sighosp.com` | `Paciente1!` |
| MEDICO | `medico@sighosp.com` | `Medico123!` |
| ENFERMERO | `enfermero@sighosp.com` | `Enferm123!` |
| ADMINISTRATIVO | `admin.hosp@sighosp.com` | `Admin123!` |
| ADMINISTRADOR | `superadmin@sighosp.com` | `Super123!` |

---

## Ejemplo de uso con curl

### 1. Login como Médico
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"correo":"medico@sighosp.com","password":"Medico123!"}'
```

### 2. Dashboard Médico (reemplaza <TOKEN> con el token recibido)
```bash
curl http://localhost:8080/api/dashboard/medico \
  -H "Authorization: Bearer <TOKEN>"
```

### 3. Registro de nuevo usuario
```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombreCompleto": "Juan Perez",
    "tipoDocumento": "CC",
    "numeroDocumento": "1023456789",
    "correo": "juan.perez@email.com",
    "telefono": "3001234567",
    "rol": "PACIENTE",
    "password": "JuanP123!"
  }'
```

---

## Consola H2 (base de datos en memoria)

URL: http://localhost:8080/h2-console  
- **JDBC URL:** `jdbc:h2:mem:sighospdb`  
- **User:** `sa`  
- **Password:** (vacío)

---

## Definition of Done – Sprint 1 ✅

- [x] Login funcional con redirección por rol (JWT devuelve el rol)
- [x] Registro de usuario guardando datos en la base de datos
- [x] Dashboards de Paciente y Médico con datos de prueba
- [x] Menú lateral que cambia según el rol (`modulosMenu` en la respuesta)
- [x] Rutas protegidas: acceso denegado sin sesión activa (F-07)
- [x] Tests automatizados cubriendo todos los criterios del DoD

---

## Preparación para Sprints siguientes

Los siguientes endpoints/entidades están listos para conectar en los próximos sprints:

- **Sprint 2:** Agregar entidades `Cita` y `DisponibilidadMedica` → conectar a `DashboardService`
- **Sprint 3:** Agregar entidad `HistoriaClinica`, `Consulta`, `Prescripcion`
- **Sprint 4:** Agregar entidades `Laboratorio`, `Farmacia`, integrar WebRTC
- **Sprint 5:** Agregar `Facturacion`, reportes, dashboard admin

La seguridad RBAC ya está configurada para todos los roles; solo agregar nuevos endpoints con `@PreAuthorize`.
