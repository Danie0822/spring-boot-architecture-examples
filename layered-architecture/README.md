# Categories API — Opción D: MVC por capas (estilo clásico Spring Boot)

> CRUD de **categorías** con la arquitectura **MVC por capas** tradicional de
> Spring Boot. Es el enfoque más extendido en la industria: Controller →
> Service → Repository → DB. Las reglas de negocio viven en el `@Service`,
> la entidad JPA ES el modelo, y las dependencias son directas sin inversión.
>
> Incluye **versionamiento de API en vivo** (`v1`/`v2`) y una capa de
> seguridad simplificada (HTTP Basic + roles Admin/Client) al estilo del
> proyecto [bookshop](https://github.com/...).

---

## 1. ¿Qué es MVC por capas?

Es la arquitectura por defecto de Spring Boot. Las capas son:

```
 ┌──────────────────────┐
 │   CONTROLLER (@RestController)   │  ← recibe HTTP, valida DTOs, invoca servicios
 ├──────────────────────┤
 │   SERVICE (@Service)            │  ← lógica de negocio + @Transactional
 ├──────────────────────┤
 │   REPOSITORY (@Repository)      │  ← acceso a datos (Spring Data JPA)
 ├──────────────────────┤
 │   MODEL (@Entity)               │  ← la entidad ES el modelo y la tabla a la vez
 └──────────────────────┘
```

**Contraste con Clean/Hexagonal:** aquí NO hay inversión de dependencias.
El `Controller` conoce al `Service`, el `Service` conoce al `Repository`,
y todos conocen la `@Entity`. Las capas son dependencias **directas**
(no hay interfaces de dominio separando el núcleo de los detalles).

---

## 2. El esqueleto

```
layered-architecture/
├── pom.xml                                        ← Build Maven: no lleva Flyway
│
├── src/main/java/com/example/
│   ├── CategoriesApiApplication.java              ← Punto de entrada Spring Boot
│   │
│   ├── model/                                     ← 🦴 MODELO (entidad JPA = tabla)
│   │   ├── Category.java                          ← @Entity con Lombok (@Data, @Builder)
│   │   │                                            Timestamps @PrePersist/@PreUpdate, @Version
│   │   └── enums/
│   │       └── Role.java                          ← Roles Admin / Client
│   │
│   ├── repository/                                ← 🦴 REPOSITORIO (capa de datos)
│   │   └── CategoryRepository.java                ← Spring Data JPA (extends JpaRepository)
│   │                                                Métodos custom: existsByName, existsByNameAndIdNot
│   │
│   ├── dto/                                       ← 🦴 DTOs (Input/Output, separados por versión)
│   │   ├── request/
│   │   │   ├── v1/CategoryRequestV1.java          ← contrato original (sin priority)
│   │   │   └── v2/CategoryRequestV2.java          ← contrato v2 (con priority)
│   │   └── response/
│   │       ├── v1/CategoryResponseV1.java         ← salida v1
│   │       ├── v2/CategoryResponseV2.java         ← salida v2 (incluye priority)
│   │       └── ApiResponse.java                   ← envoltorio estándar (success/error)
│   │
│   ├── service/                                   ← 🦴 SERVICIO (capa de negocio)
│   │   └── CategoryService.java                   ← @Service, @Transactional, @Slf4j
│   │                                                Lógica de validación, CRUD y reglas aquí
│   │
│   ├── controller/                                ← 🦴 CONTROLADOR (capa REST)
│   │   ├── CategoryControllerV1.java              ← /api/v1/categories (sin priority)
│   │   └── CategoryControllerV2.java              ← /api/v2/categories (con priority)
│   │                                                @PreAuthorize("hasRole('Admin')") en escrituras
│   │
│   ├── exception/                                 ← 🦴 EXCEPCIONES (manejo de errores)
│   │   ├── AppException.java                      ← Unificada: ErrorType + factory methods
│   │   └── GlobalExceptionHandler.java            ← @RestControllerAdvice → ApiResponse.error()
│   │
│   └── config/                                    ← 🦴 CONFIGURACIÓN (beans)
│       ├── SecurityConfig.java                    ← HTTP Basic + usuarios en memoria (Admin/Client)
│       └── OpenApiConfig.java                     ← Swagger/OpenAPI (/swagger-ui.html)
│
├── src/main/resources/
│   └── application.properties                     ← ddl-auto=update (sin migraciones Flyway),
│                                                     datasource LayeredDB, port 8083
│
└── src/test/java/.../CategoryServiceTest.java     ← Test con Mockito (mock del repositorio)
```

### Flujo típico

```
HTTP → CategoryControllerV1 → CategoryService.create(name, desc, null)
     → CategoryRepository.existsByName → CategoryRepository.save
     → Category entity (@Entity) → SQL Server
     → ApiResponse<CategoryResponseV1> → JSON
```

---

## 3. Diferencias clave con Clean Architecture y Hexagonal

| Característica | MVC por capas (este proyecto) | Clean / Hexagonal |
|---|---|---|
| **La entidad (Category)** | Es la `@Entity` JPA. Las reglas van en el `@Service` | Es un POJO puro en `domain/`. Las reglas están en la entidad misma |
| **Separación dominio/persistencia** | NO: el modelo es la tabla | SÍ: `domain/model` + `infrastructure/entity` separados |
| **Dependencia** | Directa: Controller → Service → Repository → @Entity | Invertida: todos dependen de interfaces del dominio |
| **Cambiar de BD (ej. Mongo)** | Se toca model + service + repository | Solo se cambia el adaptador de persistencia |
| **Testeo** | Mock del repositorio (Mockito) | Test puro del dominio sin mocks; adaptador falso |
| **Migraciones** | ddl-auto=update (sin Flyway) | Flyway V1, V2... (esquema versionado) |
| **Número de archivos** | Más compacto (~18) | Más (~27 cada uno) |

---

## 4. Versionamiento en vivo: v1 vs v2

Mismo enfoque que en Clean/Hexagonal: dos controladores reutilizando un único
servicio, y la entidad soporta `priority` con valor por defecto.

| | API **v1** `/api/v1/categories` | API **v2** `/api/v2/categories` |
|---|---|---|
| Campos del contrato | `name`, `description`, `active` | los de v1 **+ `priority`** |
| Al crear | `priority` = 0 (aplicado por el servicio) | el cliente envía `priority` |
| Al actualizar | **conserva** la priority existente | puede cambiarla |
| Quién escribe | `@PreAuthorize("hasRole('Admin')")` | mismo |
| Quién lee | `@PreAuthorize("hasAnyRole('Admin','Client')")` | mismo |

> **Nota sobre migraciones:** en este proyecto NO se usa Flyway. El campo
> `priority` existe desde el inicio en la `@Entity` y Hibernate lo añade
> con `ddl-auto=update`. En Clean/Hexagonal se usan migraciones versionadas
> (Flyway V1 → V2) con JPA en modo `validate`. Ambas estrategias conviven
> en la industria; en entornos regulados (banca) se prefiere Flyway por el
> control explícito del esquema.

---

## 5. Seguridad (simplificada)

- **HTTP Basic** (no JWT). En el proyecto bookshop real esto es JWT completo.
- **Usuarios en memoria:** `admin/admin123` (rol Admin), `client/client123` (rol Client).
- **Reglas:** las escrituras (POST, PUT, DELETE) requieren `hasRole('Admin')`.
  Las lecturas pueden ser Admin o Client.
- **GlobalExceptionHandler** maneja `AccessDeniedException` (403) y
  `BadCredentialsException` (401) con respuestas en español.

---

## 6. Cómo ejecutar

```bash
# 1. Requisitos: Java 21, Maven 3.9+, SQL Server en localhost:1433 con BD LayeredDB
# 2. Credenciales por variables de entorno:
export DB_USER=sa
export DB_PASSWORD='YourStrong@Passw0rd'

# 3. Compilar y correr tests (Mockito)
mvn clean verify

# 4. Arrancar (Hibernate crea/actualiza el esquema solo)
mvn spring-boot:run    # http://localhost:8083

# 5. Probar v1 (necesita autenticación Basic: admin/admin123)
curl -u admin:admin123 -X POST http://localhost:8083/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Tecnología","description":"Gadgets y electrónica"}'

# 6. Swagger UI: http://localhost:8083/swagger-ui.html
```

---

## 7. Fortalezas y costes (evaluación honesta)

✅ **Fortalezas**
- La más sencilla de las 3 arquitecturas: cualquier dev Spring Boot la entiende.
- Menos archivos, menos ceremonia, más rápido empezar.
- Swagger integrado con `@Tag`/`@Operation` y `@SecurityRequirement` para cada controller.

⚠️ **Costes**
- **Sin inversión de dependencias**: cambiar de BD toca el modelo, servicio y repositorio.
- Las reglas de negocio viven en el `@Service` (modelo anémico), no en la entidad.
- `ddl-auto=update` en la BD (sin migraciones versionadas). Funciona en desarrollo,
  pero en entornos regulados se prefiere Flyway por trazabilidad.
