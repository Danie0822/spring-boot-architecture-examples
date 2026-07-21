# Categories API — Opción C: Arquitectura Hexagonal (Ports & Adapters)

> CRUD de **categorías** con **Arquitectura Hexagonal** (Alistair Cockburn, 2005),
> pensado para entender el patrón sin complejidad de negocio. El negocio vive
> **dentro** del hexágono; todo lo técnico son **adaptadores** intercambiables
> que se conectan a través de **puertos** (interfaces).
>
> Incluye **versionamiento de API en vivo**: `v1` y `v2` son **dos adaptadores
> de entrada distintos** enchufados al MISMO puerto. Es la demostración perfecta
> del patrón.

---

## 1. ¿Qué es la Arquitectura Hexagonal?

Divide el sistema en **adentro** y **afuera**, conectados por puertos:

```
              ADAPTADORES DE ENTRADA (driving)
              REST v1 · REST v2 · (futuro: CLI, Kafka...)
                       │  llaman al
                       ▼
   ┌──────────── PUERTO DE ENTRADA ─────────────┐
   │          ManageCategoryUseCase (in)        │
   │   ┌───────────────────────────────────┐    │
   │   │  HEXÁGONO (adentro)               │    │
   │   │  · domain/model: Category         │    │
   │   │  · application: CategoryService   │    │
   │   │   (implementa puerto IN, usa OUT) │    │
   │   └───────────────────────────────────┘    │
   │          CategoryRepositoryPort (out)      │
   └──────────── PUERTO DE SALIDA ──────────────┘
                       ▲  implementa el
                       │
              ADAPTADORES DE SALIDA (driven)
              SQL Server/JPA · (test: repositorio en memoria)
```

**Principio clave:** la simetría. Tanto el lado "usuario" como el lado "datos"
son adaptadores enchufables. **Añadir la API v2 = añadir un adaptador nuevo**,
sin tocar el hexágono. Este proyecto lo demuestra literalmente.

---

## 2. El esqueleto: cada hueso explicado

```
hexagonal-architecture/
├── pom.xml                                            ← Build Maven: dependencias y versión (SemVer)
│
├── src/main/java/com/example/
│   ├── CategoriesApiApplication.java                  ← Punto de entrada Spring Boot (un adaptador más)
│   │
│   ├── domain/                                        ← 🦴 HUESO 1: NÚCLEO DEL HEXÁGONO
│   │   ├── model/
│   │   │   └── Category.java                          ← Entidad inmutable, POJO puro (reglas: nombre
│   │   │                                                  obligatorio, prioridad ≥ 0, valor por defecto)
│   │   ├── exception/
│   │   │   ├── DomainValidationException.java         ← Violación de regla (→ HTTP 422)
│   │   │   └── CategoryNotFoundException.java         ← No encontrado (→ HTTP 404)
│   │   └── port/                                      ← 🦴 HUESO 2: LOS PUERTOS (el alma del patrón)
│   │       ├── in/
│   │       │   └── ManageCategoryUseCase.java         ← PUERTO DE ENTRADA: lo que el hexágono OFRECE.
│   │       │                                            Incluye los Commands; 'priority' es Integer
│   │       │                                            opcional → UN puerto sirve a v1 y v2
│   │       └── out/
│   │           └── CategoryRepositoryPort.java        ← PUERTO DE SALIDA: lo que el hexágono NECESITA
│   │
│   ├── application/                                   ← 🦴 HUESO 3: SERVICIO DE APLICACIÓN
│   │   └── service/
│   │       └── CategoryService.java                   ← Implementa el puerto IN usando el puerto OUT
│   │                                                    (orquesta el dominio; ignora REST y BD)
│   │
│   └── infrastructure/                                ← 🦴 HUESO 4: ADAPTADORES (fuera del hexágono)
│       ├── adapter/
│       │   ├── in/                                    ← Adaptadores de ENTRADA (llaman al hexágono)
│       │   │   ├── rest/v1/
│       │   │   │   ├── CategoryRestAdapterV1.java     ← API v1: envía priority=null en los Commands
│       │   │   │   └── dto/CategoryRequestV1.java     ← DTOs del contrato v1 (sin priority)
│       │   │   │   └── dto/CategoryResponseV1.java
│       │   │   ├── rest/v2/
│       │   │   │   ├── CategoryRestAdapterV2.java     ← API v2: envía la priority informada
│       │   │   │   └── dto/CategoryRequestV2.java     ← DTOs del contrato v2 (con priority)
│       │   │   │   └── dto/CategoryResponseV2.java
│       │   │   └── GlobalExceptionHandler.java        ← Excepciones del hexágono → HTTP (v1 y v2)
│       │   └── out/                                   ← Adaptadores de SALIDA (el hexágono los llama)
│       │       └── persistence/
│       │           ├── CategoryPersistenceAdapter.java    ← IMPLEMENTA el puerto OUT con JPA
│       │           ├── entity/CategoryJpaEntity.java      ← Entidad JPA (anotaciones solo aquí)
│       │           ├── repository/CategoryJpaRepository.java ← Spring Data JPA
│       │           └── mapper/CategoryPersistenceMapper.java ← JPA ↔ Dominio
│       └── config/
│           └── HexagonConfig.java                     ← Conecta puertos con adaptadores (beans)
│
├── src/main/resources/
│   ├── application.yml                                ← Config (datasource, JPA validate, Flyway)
│   └── db/migration/
│       ├── V1__create_categories_table.sql            ← Migración V1: esquema inicial (API v1)
│       └── V2__add_priority_to_categories.sql         ← Migración V2: nuevo campo (API v2)
│
└── src/test/java/.../CategoryServiceTest.java         ← Test del hexágono con adaptador FALSO en memoria
```

### Flujo de una petición (ej. `POST /api/v2/categories`)

```
HTTP JSON → CategoryRestAdapterV2 → CreateCategoryCommand(name, desc, priority)
        → ManageCategoryUseCase (puerto IN) → CategoryService → Category.create() valida
        → CategoryRepositoryPort (puerto OUT) → CategoryPersistenceAdapter
        → CategoryJpaRepository → SQL Server
        → CategoryResponseV2.from() → JSON con priority
```

**Observa la diferencia con Clean Architecture:** aquí el contrato de entrada
(`ManageCategoryUseCase`) también es una interfaz del dominio, y los datos cruzan
el hexágono como *Commands*, no como DTOs web.

---

## 3. Versionamiento en vivo: v1 vs v2 como DOS ADAPTADORES

La Hexagonal brilla aquí: **versionar la API no es modificar código, es enchufar
un adaptador nuevo**:

| | API **v1** `/api/v1/categories` | API **v2** `/api/v2/categories` |
|---|---|---|
| Adaptador | `CategoryRestAdapterV1` | `CategoryRestAdapterV2` (nuevo, aditivo) |
| Campos del contrato | `name`, `description`, `active` | los de v1 **+ `priority`** |
| Migración de BD | `V1__create_categories_table.sql` | `V2__add_priority_to_categories.sql` |
| Command que envía | `priority = null` siempre | `priority` informada por el cliente |
| Al actualizar | **conserva** la priority existente | puede cambiarla |

**Lo que NO cambió al añadir v2:** el puerto IN, el servicio, el dominio, el
puerto OUT y el adaptador de persistencia. Cero modificaciones = cero riesgo de
romper v1. Cambio retrocompatible ⇒ en SemVer es un **MINOR**: `1.0.0 → 1.1.0`.

### CRUD expuesto (idéntico en ambas versiones, salvo el campo nuevo)

| Método | Endpoint v1 / v2               | Operación del puerto IN        | Respuestas      |
|--------|--------------------------------|--------------------------------|-----------------|
| POST   | `/api/v{1,2}/categories`       | `createCategory(command)`      | 201 / 400 / 422 |
| GET    | `/api/v{1,2}/categories/{id}`  | `getCategoryById(id)`          | 200 / 404       |
| GET    | `/api/v{1,2}/categories`       | `getAllCategories()`           | 200             |
| PUT    | `/api/v{1,2}/categories/{id}`  | `updateCategory(id, command)`  | 200 / 404 / 422 |
| DELETE | `/api/v{1,2}/categories/{id}`  | `deleteCategory(id)`           | 204 / 404       |

---

## 4. Versionamiento (resumen de los 4 niveles)

| Nivel | Mecanismo | Dónde |
|-------|-----------|-------|
| **Artefacto** | Semantic Versioning (`1.1.0-SNAPSHOT` → `1.1.0` al liberar) | `pom.xml → <version>` |
| **API REST** | Versión en la URL: un adaptador por versión (`v1`, `v2`) | `infrastructure/adapter/in/rest/` |
| **Base de datos** | Migraciones Flyway **inmutables** (`V1__`, `V2__`) + JPA `validate` | `resources/db/migration/` |
| **Datos (concurrencia)** | Bloqueo optimista (`version`) + auditoría (`created_at`/`updated_at`) | `CategoryJpaEntity` |

---

## 5. Cómo ejecutar

```bash
# 1. Requisitos: Java 21, Maven 3.9+, SQL Server en localhost:1433 con la BD ExampleDB
# 2. Credenciales por variables de entorno (nunca hardcodeadas):
export DB_USER=sa
export DB_PASSWORD='YourStrong@Passw0rd'

# 3. Compilar y correr tests (el hexágono se prueba con adaptador en memoria)
mvn clean verify

# 4. Arrancar (Flyway aplica V1 y V2 automáticamente)
mvn spring-boot:run    # escucha en http://localhost:8082

# 5. Probar v1 (sin priority)
curl -X POST http://localhost:8082/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Tecnología","description":"Gadgets y electrónica"}'

# 6. Probar v2 (con priority)
curl -X POST http://localhost:8082/api/v2/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Deportes","description":"Artículos deportivos","priority":7}'
```

---

## 6. Fortalezas y costes (evaluación honesta)

✅ **Fortalezas**
- Simetría total: añadir un canal (v2, un CLI, Kafka) = nuevo adaptador, cero cambios internos.
- Tests del negocio sin Spring ni BD real: el puerto OUT se sustituye por un stub en memoria (ver `CategoryServiceTest`).
- Los Commands dejan explícito qué datos necesita cada operación: contratos claros.

⚠️ **Costes**
- Requiere disciplina para no "filtrar" tipos de infraestructura hacia el hexágono.
- En CRUDs triviales puede parecer sobreingeniería (su valor se nota al crecer).
