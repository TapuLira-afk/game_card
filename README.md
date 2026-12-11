# Creature Nexus 🃏

**Creature Nexus** es un juego de cartas coleccionables (CCG) contra la máquina, construido con **Spring Boot** y **Thymeleaf**. Creas cartas de criaturas por elemento, construyes mazos según tres perfiles de partida (corta / media / larga) y te enfrentas al ordenador en combates por rondas donde importan la efectividad de elementos, la posición (ataque/defensa) y las estadísticas de cada criatura.

## ✨ Características

- **Gestión de cartas (criaturas)**: crear, editar y eliminar criaturas con nombre, elemento, ataque, defensa, vida e imagen (con imagen por defecto según el elemento).
- **Elementos con efectividad tipo Pokémon**: unos elementos son super efectivos (×1.5) o débiles (×0.5) frente a otros (fuego, agua, planta, lodo…).
- **Tres reglas de partida**:
  | Regla | Cartas distintas | Coste máximo | Rondas | Cartas por tablero |
  |-------|------------------|--------------|--------|--------------------|
  | Corta | 8               | 100          | 3      | 3                  |
  | Media | 10              | 150          | 5      | 4                  |
  | Larga | 14              | 200          | 10     | 5                  |
  Cada regla exige además un mínimo de cartas de cada elemento.
- **Construcción de mazos validada**: número exacto de cartas, coste total (el valor de una carta es el promedio de ataque + defensa + vida) y mínimo por elemento.
- **Motor de combate**: en cada ronda eliges una criatura de tu tablero, el bot elige la suya y se simulan turnos de daño aplicando efectividad de elementos y posición (una criatura en *defensa* ataca al 50 % pero multiplica su defensa por 3). Gana la partida quien gane más rondas.
- **Mazos del bot**: mazos automáticos (`mazo-atk`, `mazo-def`, `mazo-equ`) creados para cada regla.
- **Historial de partidas terminadas** con filtro por tipo de partida.
- **Paginación y filtrado por elemento** en la colección de cartas.

## 🛠️ Stack tecnológico

| Tecnología       | Detalle                                        |
|------------------|------------------------------------------------|
| Java             | 21                                             |
| Spring Boot      | 3.5.3                                          |
| Spring Web       | Controladores MVC (`@Controller`)              |
| Spring Data JPA  | Entidades y repositorios (Hibernate)           |
| Thymeleaf        | Plantillas server-side                         |
| Spring Validation| JSR-380 con grupos (`OnFormulario`)            |
| MariaDB          | Base de datos (`mariadb-java-client`)          |
| Lombok           | Generación de getters/setters                  |
| Docker / Compose | Entorno empaquetado app + BD                   |
| Testcontainers   | Pruebas de integración con MariaDB             |

## 📂 Estructura del proyecto

Arquitectura en capas (hexagonal / limpia): el dominio no conoce Spring, y la infraestructura depende del dominio.

```
src/main/java/com/game/card
├── CardApplication.java            # Punto de entrada
├── Application
│   ├── UseCase                     # Interfaces de caso de uso (contratos)
│   └── Service                     # Implementaciones (lógica de negocio)
├── domain
│   ├── model                       # Entidades: Criatura, Mazo, Partida, Reglas, Rondas, Tipo
│   ├── value_object                # VO: Posicion, Danos, Resultado, NumeroElemento, CosteTipo
│   └── exception                   # ResourceNotFoundException
└── infraestructure
    ├── Controller                  # Controladores MVC (Thymeleaf)
    ├── repository                  # Repositorios Spring Data JPA
    └── validation                  # Grupos de validación
```

## 🚀 Puesta en marcha

### Requisitos

- **Java 21** y **Maven** (o el wrapper `./mvnw`)
- **Docker** (opcional, para levantar app + BD)

### Opción A — Docker (recomendado)

```bash
docker compose up -d --build
```

- Aplicación: http://localhost:8080
- Base de datos: `localhost:3307` (expuesta al host)

Otras tareas útiles:

```bash
docker compose down                  # detener y eliminar
docker compose up -d --build app     # solo la aplicación
docker compose logs -f app           # ver logs de la app
```

> La app recibe la conexión mediante `SPRING_DATASOURCE_URL` (apuntando al servicio `db` interno de compose) y los datos se persisten en el volumen `card-db-data`.

### Opción B — Desarrollo local

1. **Levanta la base de datos** (puede ser solo el servicio de compose):

   ```bash
   docker compose up -d db
   ```

   O una instancia local de MariaDB con la base de datos `card_game` creada.

2. **Configura la conexión** (opcional, si difiere de `application.properties`):

   ```bash
   export SPRING_DATASOURCE_URL=jdbc:mariadb://localhost:3307/card_game?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
   export SPRING_DATASOURCE_USERNAME=lira
   export SPRING_DATASOURCE_PASSWORD=<tu_password>
   ```

3. **Ejecuta la aplicación**:

   ```bash
   ./mvnw spring-boot:run
   ```

4. Abre **http://localhost:8080**

> `spring.jpa.hibernate.ddl-auto=update` crea las tablas automáticamente. Los scripts `db/init.sql` y `db/data_base.sql` quedan disponibles (descomentados en `application.properties`) como alternativa de carga manual.

## 🕹️ Rutas de la aplicación

| Ruta | Método | Descripción |
|------|--------|-------------|
| `/` o `/inicio` | GET | Portada con destacados |
| `/cartas` | GET | Colección de cartas (paginada, filtro por elemento) |
| `/cartas/nueva` | GET / POST | Crear criatura |
| `/cartas/{id}/editar` | GET / POST | Editar criatura |
| `/cartas/{id}/eliminar` | POST | Eliminar criatura |
| `/mazos` | GET | Mazos por regla (`?tipoRegla=corta\|media\|larga`) |
| `/mazo/nueva` | GET / POST | Crear mazo |
| `/mazo/{id}/editar` | GET / POST | Editar mazo |
| `/mazos/{id}/eliminar` | POST | Eliminar mazo |
| `/nueva-partida` | GET / POST | Crear partida (elige mazo + reglas) |
| `/combate/{id}` | GET / POST | Sala de combate / jugar ronda |
| `/combate/{id}/resultado` | GET | Resultado final de la partida |
| `/combate/{id}/abandonar` | POST | Abandonar partida |
| `/historial` | GET | Partidas terminadas (`?tipo=3\|5\|7`) |