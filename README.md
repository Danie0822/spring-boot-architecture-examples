# Categories API — Evaluación de arquitecturas candidatas

Repositorio de evaluación para definir la **estructura estándar** de una API.
Cada carpeta es un proyecto Maven/Spring Boot independiente, con el **mismo
CRUD de categorías** sobre SQL Server, para comparar 3 arquitecturas en
igualdad de condiciones y sin complejidad de negocio que distraiga.

**Las 3 incluyen una demostración de versionamiento en vivo:** la API `v1`
(campos originales) y la `v2` (añade el campo `priority`) conviven sin
romperse entre sí.

| Carpeta | Arquitectura | Autor del patrón | Puerto | BD |
|---|---|---|---|---|
| `clean-architecture/` | Clean Architecture (círculos concéntricos) | Robert C. Martin | 8081 | ExampleDB + Flyway |
| `hexagonal-architecture/` | Hexagonal (Ports & Adapters) | Alistair Cockburn | 8082 | ExampleDB + Flyway |
| `layered-architecture/` | MVC por capas clásico (Spring Boot) | Comunidad Spring | 8083 | LayeredDB + Hibernate |

---

## Base de datos

| Arquitectura | Base de datos | Esquema |
|---|---|---|
| Clean + Hexagonal | `ExampleDB` | Migraciones Flyway V1 (tabla) + V2 (columna priority) |
| MVC Layered | `LayeredDB` | `ddl-auto=update` (Hibernate crea/esquema solo) |

Ambas BDs tienen la misma tabla `categories` con la misma estructura lógica
(id, name, unique, description, active, priority, timestamps, version).

---

## Recomendación

Las tres son válidas. La decisión depende del contexto:

- **MVC por capas** es la más rápida de arrancar y de entender. **Ideal para
  APIs pequeñas, equipos junior o proyectos con alcance acotado.** El coste
  visible: si crece o cambia de BD, toca retocar las 3 capas.

- **Clean Architecture** protege la lógica de negocio de los detalles técnicos.
  **Para sistemas que vivirán años** y van a cambiar de tecnologías (BD,
  frameworks...), paga la inversión inicial. La granularidad (1 clase por caso
  de uso o servicio con N métodos) se adapta al tamaño de cada operación.

- **Hexagonal** es la más explícita si el sistema tendrá **múltiples canales
  de entrada** (REST + eventos + batch + CLI...). El versionamiento de APIs
  encaja perfectamente en la metáfora: cada versión es un adaptador enchufado
  al mismo puerto.

El CRUD, los tests y el versionamiento (SemVer + API v1/v2) están
implementados igual en las tres para decidir con código real en la mano.
