# Categories API — Opción B: Clean Architecture (Robert C. Martin)

> CRUD de **categorías** con **Clean Architecture** ("Uncle Bob", 2012), pensado
> para entender el patrón sin complejidad de negocio. Las dependencias apuntan
> siempre **hacia adentro**: los círculos externos (frameworks, BD, web) dependen
> de los internos (casos de uso, dominio), nunca al revés.
>
> Incluye **versionamiento de API en vivo**: `v1` (contrato original) y `v2`
> (añade el campo `priority`) conviviendo sobre el mismo núcleo.

---

## 1. ¿Qué es Clean Architecture?

Organiza el código en **círculos concéntricos**:

```
┌─────────────────────────────────────────────────┐
│  INFRASTRUCTURE  (frameworks: Spring, JPA, REST)│  ← círculo externo (detalles)
│  ┌───────────────────────────────────────────┐  │
│  │  APPLICATION  (casos de uso del negocio)  │  │
│  │  ┌─────────────────────────────────────┐  │  │
│  │  │  DOMAIN  (entidades + reglas puras) │  │  │  ← círculo interno (lo valioso)
│  │  └─────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
        Regla de dependencia: solo hacia adentro →
```

**Principio clave:** el dominio no depende de nada técnico. Si mañana se cambia
Spring por Quarkus, o SQL Server por otra BD, los círculos internos **no se tocan**.

---

## 2. El esqueleto: cada hueso explicado

```
clean-architecture/
├── pom.xml                                      ← Build Maven: dependencias y versión del artefacto (SemVer)
│
├── src/main/java/com/example/
│   ├── CategoriesApiApplication.java            ← Punto de entrada Spring Boot (detalle, no núcleo)
│   │
│   ├── domain/                                  ← 🦴 HUESO 1: DOMINIO (círculo interno)
│   │   ├── model/
│   │   │   └── Category.java                    ← Entidad inmutable, POJO puro (reglas: nombre
│   │   │                                            obligatorio, prioridad ≥ 0, valor por defecto)
│   │   ├── exception/
│   │   │   ├── DomainValidationException.java   ← Violación de regla de negocio (→ HTTP 422)
│   │   │   └── CategoryNotFoundException.java   ← Recurso inexistente (→ HTTP 404)
│   │   └── repository/
│   │       └── CategoryRepository.java          ← Gateway (interfaz): el dominio dice QUÉ necesita
│   │
│   ├── application/                             ← 🦴 HUESO 2: APLICACIÓN (casos de uso)
│   │   ├── service/
│   │   │   └── CategoryService.java             ← UN servicio con los 5 casos de uso del CRUD
│   │   │                                            (ver §3: por qué un servicio y no 5 clases)
│   │   └── dto/
│   │       ├── v1/CategoryRequestV1.java        ← DTOs del contrato v1 (sin priority)
│   │       ├── v1/CategoryResponseV1.java
│   │       ├── v2/CategoryRequestV2.java        ← DTOs del contrato v2 (con priority)
│   │       └── v2/CategoryResponseV2.java
│   │
│   └── infrastructure/                          ← 🦴 HUESO 3: INFRAESTRUCTURA (círculo externo)
│       ├── persistence/
│       │   ├── entity/CategoryJpaEntity.java    ← Entidad JPA (anotaciones solo aquí)
│       │   ├── repository/CategoryJpaRepository.java ← Spring Data JPA
│       │   ├── mapper/CategoryPersistenceMapper.java ← Anti-Corruption Layer JPA ↔ Dominio
│       │   └── adapter/CategoryRepositoryAdapter.java ← IMPLEMENTA el gateway del dominio
│       ├── rest/
│       │   ├── v1/CategoryControllerV1.java     ← API v1: pasa priority=null al servicio
│       │   ├── v2/CategoryControllerV2.java     ← API v2: pasa la priority informada
│       │   └── GlobalExceptionHandler.java      ← Excepciones de dominio → HTTP (sirve a v1 y v2)
│       └── config/
│           └── ApplicationConfig.java           ← Wiring: registra el CategoryService como bean
│
├── src/main/resources/
│   ├── application.yml                          ← Config (datasource, JPA validate, Flyway)
│   └── db/migration/
│       ├── V1__create_categories_table.sql      ← Migración V1: esquema inicial (API v1)
│       └── V2__add_priority_to_categories.sql   ← Migración V2: nuevo campo (API v2)
│
└── src/test/java/.../CategoryTest.java          ← Tests del dominio: puros, sin Spring ni BD
```

### Flujo de una petición (ej. `POST /api/v2/categories`)

```
HTTP → CategoryControllerV2 → CategoryService.create(name, desc, priority)
     → Category.create() valida reglas → CategoryRepository (interfaz del dominio)
     → CategoryRepositoryAdapter → CategoryJpaRepository → SQL Server
     → CategoryResponseV2.from() → JSON con priority
```

---

## 3. ¿1 clase por caso de uso o un servicio? (decisión de diseño)

En muchos ejemplos de Clean Architecture verás **una clase por caso de uso**
(`CreateCategoryUseCase`, `GetCategoryUseCase`...). Aquí usamos **un solo
`CategoryService`** con un método por operación. ¿Se rompe el patrón? **No.**

- Lo que Clean Architecture SÍ exige (y este proyecto cumple):
  1. La regla de dependencia (todo apunta hacia adentro)
  2. La lógica de aplicación vive en `application/`, sin frameworks
  3. El dominio protege sus invariantes
- La granularidad "1 operación = 1 clase" es solo una **convención** útil
  cuando los casos de uso tienen **dependencias distintas**.

| Estilo | Ventaja | Riesgo |
|---|---|---|
| 1 clase por caso de uso | SRP estricto; dependencias mínimas por clase | Muchas clases, ceremonia |
| **1 servicio con N métodos** (este proyecto) | Menos archivos; ideal cuando todas las operaciones comparten la misma dependencia | Si crece con dependencias heterogéneas → *"god service"* |

**Regla práctica aplicada aquí:** las 5 operaciones del CRUD comparten la misma
dependencia (`CategoryRepository`), así que se agrupan. Si mañana `create`
necesita un notificador o `delete` un servicio de auditoría, esa operación
se extrae a su propia clase.

---

## 4. Versionamiento en vivo: v1 vs v2

El proyecto demuestra cómo evolucionar una API **sin romper a los clientes existentes**:

| | API **v1** `/api/v1/categories` | API **v2** `/api/v2/categories` |
|---|---|---|
| Campos del contrato | `name`, `description`, `active` | los de v1 **+ `priority`** |
| Migración de BD | `V1__create_categories_table.sql` | `V2__add_priority_to_categories.sql` |
| Al crear | `priority` queda en 0 (DEFAULT) | el cliente envía `priority` |
| Al actualizar | **conserva** la priority existente | puede cambiarla |
| ¿Quién la usa? | clientes antiguos (no migran) | clientes nuevos |

**Claves del diseño:**
- El **servicio es único**: recibe `priority` como `Integer` opcional (null = v1).
- El **dominio** aplica el valor por defecto (`Category.DEFAULT_PRIORITY = 0`).
- La **migración V2** es retrocompatible: `DEFAULT 0` rellena las filas antiguas.
- Cambio retrocompatible ⇒ en SemVer es un **MINOR**: `1.0.0 → 1.1.0`.

### CRUD expuesto (idéntico en ambas versiones, salvo el campo nuevo)

| Método | Endpoint v1 / v2               | Método del servicio        | Respuestas      |
|--------|--------------------------------|----------------------------|-----------------|
| POST   | `/api/v{1,2}/categories`       | `create(...)`              | 201 / 400 / 422 |
| GET    | `/api/v{1,2}/categories/{id}`  | `getById(id)`              | 200 / 404       |
| GET    | `/api/v{1,2}/categories`       | `list()`                   | 200             |
| PUT    | `/api/v{1,2}/categories/{id}`  | `update(...)`              | 200 / 404 / 422 |
| DELETE | `/api/v{1,2}/categories/{id}`  | `delete(id)`               | 204 / 404       |

---

## 5. Versionamiento (resumen de los 4 niveles)

| Nivel | Mecanismo | Dónde |
|-------|-----------|-------|
| **Artefacto** | Semantic Versioning (`1.1.0-SNAPSHOT` → `1.1.0` al liberar) | `pom.xml → <version>` |
| **API REST** | Versión en la URL: `/api/v1` y `/api/v2` conviviendo | `infrastructure/rest/v1` y `v2` |
| **Base de datos** | Migraciones Flyway **inmutables** (`V1__`, `V2__`) + JPA `validate` | `resources/db/migration/` |
| **Datos (concurrencia)** | Bloqueo optimista (`version`) + auditoría (`created_at`/`updated_at`) | `CategoryJpaEntity` |

---

## 6. Cómo ejecutar

```bash
# 1. Requisitos: Java 21, Maven 3.9+, SQL Server en localhost:1433 con la BD ExampleDB
# 2. Credenciales por variables de entorno (nunca hardcodeadas):
export DB_USER=sa
export DB_PASSWORD='YourStrong@Passw0rd'

# 3. Compilar y correr los tests del dominio
mvn clean verify

# 4. Arrancar (Flyway aplica V1 y V2 automáticamente)
mvn spring-boot:run    # escucha en http://localhost:8081

# 5. Probar v1 (sin priority)
curl -X POST http://localhost:8081/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Tecnología","description":"Gadgets y electrónica"}'

# 6. Probar v2 (con priority)
curl -X POST http://localhost:8081/api/v2/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Deportes","description":"Artículos deportivos","priority":7}'
```

---

## 7. Fortalezas y costes (evaluación honesta)

✅ **Fortalezas**
- Dominio 100% aislado y testeable sin frameworks (ver `CategoryTest`).
- Añadir la API v2 no tocó ni dominio ni servicio: solo DTOs y un controlador.
- Con el servicio único, la estructura queda ligera sin renunciar al patrón.

⚠️ **Costes**
- Más clases y mappers (DTO↔Dominio↔JPA) que un CRUD en capas clásico.
- El equipo debe disciplinarse con la regla de dependencia (nada apunta hacia afuera).

---

## 8. ¿Y si un día cambiamos de base de datos? (ej. SQL Server → MongoDB)

**La misma garantía que ofrece la Arquitectura Hexagonal.** El mecanismo es
idéntico, solo cambia el nombre:

| Concepto | Clean Architecture | Hexagonal |
|---|---|---|
| Interfaz que el dominio define | `CategoryRepository` (gateway) | `CategoryRepositoryPort` (puerto OUT) |
| Implementación técnica | `CategoryRepositoryAdapter` | `CategoryPersistenceAdapter` |

**Evidencia en este repo:** los imports de JPA (`jakarta.persistence.*`,
`org.springframework.data.*`) aparecen SOLO en 2 archivos, ambos dentro de
`infrastructure/persistence/`. El dominio, el servicio y los controladores
no saben qué base de datos hay detrás.

### Qué TOCARÍA un cambio a MongoDB (solo infraestructura)

```
1. pom.xml
   - quitar spring-boot-starter-data-jpa y flyway
   + añadir spring-boot-starter-data-mongodb

2. application.yml
   - quitar datasource/jpa/flyway
   + spring.data.mongodb.uri: mongodb://localhost:27017/ExampleDB

3. Sustituir el paquete infrastructure/persistence/ por uno nuevo, p.ej:
   infrastructure/persistence/mongo/
   ├── CategoryDocument.java        ← @Document en lugar de @Entity
   ├── CategoryMongoRepository.java ← extends MongoRepository
   ├── CategoryMongoMapper.java     ← Document ↔ Dominio
   └── CategoryMongoAdapter.java    ← implements CategoryRepository  ← ¡la MISMA interfaz!
```

### Qué NO se tocaría (el 80% del código)

| Capa | ¿Cambia? |
|---|---|
| `domain/` (Category, excepciones, `CategoryRepository`) | ❌ Nada |
| `application/` (`CategoryService`, DTOs v1/v2) | ❌ Nada |
| `infrastructure/rest/` (controladores v1/v2, exception handler) | ❌ Nada |
| `infrastructure/config/ApplicationConfig.java` | ❌ Nada (inyecta la **interfaz**, Spring le da la nueva implementación) |
| Tests del dominio | ❌ Nada (siguen pasando sin BD) |

Es decir: **cambiar de BD = borrar un adaptador y escribir otro**, exactamente
igual que en la Hexagonal. Esa es la recompensa de la Inversión de Dependencias:
`CategoryService` depende de la abstracción `CategoryRepository`, no de JPA.
