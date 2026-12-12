# 🃏 Game Card

Juego de cartas por web: construye mazos de criaturas y combátelos contra el **ordenador** ronda a ronda.
Inspirado en un clásico juego de cartas y con un guiño de humor político: elige tu criatura, ponla en
**Ataque** o **Defensa** y observa la batalla en el log.

## ✨ Características principales

- **Inicio** con las criaturas más fuertes por elemento (`/inicio`).
- **Gestión de cartas**: crear, editar y eliminar criaturas (con subida de imagen o imagen por defecto
  según el elemento), paginación y filtro por elemento (`/cartas`).
- **Gestor de mazos** por tipo de regla (`corta` / `media` / `larga`) con validación de coste,
  criaturas distintas y elementos obligatorios.
- **Mazos del bot**: `mazo-atk`, `mazo-def` y `mazo-equ` generados automáticamente para cada regla;
  en cada partida se elige aleatoriamente uno de ellos como rival.
- **Combate 1v1 contra el PC**: en cada ronda eliges una criatura y su posición; log de batalla con el
  desglose de daños; marcador y empates.
- **Historial de partidas** con filtro por tipo de partida y pantalla de **resultado** con el detalle.
- **Documentación en la propia app** con reglas, posiciones y contras (`/documentacion`).

## 🛠 Stack tecnológico

| Capa | Tecnología |
|---|---|
| Lenguaje | **Java 17** |
| Framework | **Spring Boot 4.1.2** (Web MVC · Data JPA · Validation) |
| Frontend | **Thymeleaf** + **jQuery** |
| Base de datos | **MariaDB** (imagen `mariadb:11.4` en Docker) |
| Utilidades | **Lombok** |
| Contenedores | **Docker** (build multi-stage) + **docker-compose** |

## 🏗 Arquitectura

**Hexagonal**:

- `domain` → entidades, value objects y excepciones. Sin dependencias de frameworks.
- `Application` → interfaces `UseCase` (puertos) e implementaciones `Service` (adaptadores de aplicación).
- `infraestructure` → controllers Spring MVC, DTOs y repositorios Spring Data (adaptadores de infraestructura).

Los controllers dependen únicamente de los puertos `UseCase`, que implementan los `Service` de
aplicación.

### Dominio

| Entidad | Descripción |
|---|---|
| `Criatura` | Carta: nombre, ataque, defensa, vida, valor, elemento e imagen |
| `Tipo` | Elemento y sus relaciones (eficaz / débil) |
| `Mazo` | Colección de criaturas con nombre y reglas asociadas |
| `Reglas` | Reglas de partida: criaturas distintas, coste, rondas, tablero y elementos |
| `Partida` | Combate con marcador, rondas y estado |
| `Rondas` | Ronda: criaturas elegidas, tablero y baraja |
| `HistorialPartida` | Partida finalizada con su resultado |

Value objects: `NumeroElemento` (elemento + cantidad exigida), `Posicion` (`ATAQUE` / `DEFENSA`) y
`Danos` (daños de una ronda).

### Reglas de partida

| Regla | Criaturas distintas | Coste máximo | Rondas | Cartas en tablero | Elementos |
|---|---|---|---|---|---|
| **Corta** | 8 | 100 | 3 | 3 | 2 |
| **Media** | 10 | 150 | 5 | 4 | 2 |
| **Larga** | 14 | 200 | 10 | 5 | 3 |

### Elementos y combate

Cinco elementos: **Fuego**, **Planta**, **Agua**, **Woke** y **Racista**.

Multiplicadores aplicados en cada ronda:

| Relación | Multiplicador |
|---|---|
| Eficaz (contrarresta al rival) | **×1.5** |
| Débil (es contrarrestada) | **×0.5** |
| Neutra | **×1.0** |

Posiciones:

- **Ataque (por defecto)**: la criatura mantiene sus estadísticas base.
- **Defensa**: la defensa se multiplica por **×1.6**, pero su ataque se reduce a **×0.5**.

## 🐳 Ejecución con Docker (recomendado)

`docker-compose.yml` arranca tres servicios:

| Servicio | Imagen | Puerto | Descripción |
|---|---|---|---|
| `game_card_db` | `mariadb:11.4` | — (interno) | BD `card_game` con los datos semilla (script de init) |
| `app` | construida con `Dockerfile` | **8085** → 8080 | La web (usuario no-root, `MaxRAMPercentage=75`) |
| `phpmyadmin` | `phpmyadmin` | **8086** | Panel de administración de la BD (usuario `lira`) |

```bash
export DB_PASSWORD=12345678   # debe coincidir con la contraseña de application.properties
docker compose up --build
```

- App: <http://localhost:8085>
- phpMyAdmin: <http://localhost:8086> (inicia sesión como `lira`)

## 🗺 Rutas

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/` · `/inicio` | Inicio: criaturas destacadas |
| GET | `/cartas` | Listado de cartas (paginación, filtro por elemento) |
| GET/POST | `/cartas/nueva` | Nueva carta |
| GET/POST | `/cartas/{id}/editar` | Editar carta |
| POST | `/cartas/{id}/eliminar` | Eliminar carta |
| GET | `/mazos?tipoRegla=corta\|media\|larga` | Mazos por reglas (crea los bots si no existen) |
| GET/POST | `/mazo/nueva` | Crear mazo |
| GET/POST | `/mazo/{id}/editar` | Editar mazo |
| POST | `/mazos/{id}/eliminar` | Eliminar mazo |
| GET/POST | `/nueva-partida` | Crear partida contra un mazo bot |
| GET/POST | `/combate/{id}` | Ronda: elegir criatura + posición |
| POST | `/combate/{id}/abandonar` | Abandonar partida |
| GET | `/historial?tipo=3\|5\|7` | Historial de partidas (filtro por tipo) |
| GET | `/resultado/{id}` | Resultado de una partida |
| GET | `/documentacion` | Documentación de reglas en la app |

## 📂 Estructura del proyecto

```
game_card/
├── Dockerfile                     # build multi-stage (Maven → JRE 17, usuario no-root)
├── docker-compose.yml             # app + MariaDB + phpMyAdmin
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/game/card/
    │   │   ├── domain/
    │   │   │   ├── model/         (Criatura, Tipo, Mazo, Reglas, Partida, Rondas, HistorialPartida)
    │   │   │   ├── value_object/  (NumeroElemento, Posicion, Danos)
    │   │   │   └── exception/     (ResourceNotFoundException, …)
    │   │   ├── Application/
    │   │   │   ├── UseCase/       (interfaces de puertos)
    │   │   │   └── Service/       (implementaciones: Mazo, Criatura, Reglas, Partida, Rondas, Historial)
    │   │   └── infraestructure/
    │   │       ├── Controller/    (CriaturaController, MazoController, PartidaController)
    │   │       ├── dto/
    │   │       └── repository/    (repositorios Spring Data JPA)
    │   └── resources/
    │       ├── application.properties
    │       ├── db/data_base.sql   # datos semilla (66 criaturas, reglas, tipos)
    │       ├── templates/         (Thymeleaf: inicio, cartas, mazos, combate, historial, resultado…)
    │       └── static/
    └── test/
        └── java/com/game/card/CardApplicationTests.java
```