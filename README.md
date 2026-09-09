# PDS Learning

Plataforma de gestión de cursos de aprendizaje interactivo desarrollada en Java. Permite a los usuarios crear, inscribirse y estudiar cursos con distintos tipos de preguntas y estrategias de aprendizaje adaptativas.

## Tecnologías

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.6+-C71A36?logo=apachemaven)
![Hibernate](https://img.shields.io/badge/Hibernate-6.4.1-59666C?logo=hibernate)
![SQLite](https://img.shields.io/badge/SQLite-3-003B57?logo=sqlite)
![Swing](https://img.shields.io/badge/UI-Swing-blue)

## Características

- **Autenticación**: registro e inicio de sesión de usuarios
- **Catálogo de cursos** con categorías y niveles de dificultad
- **4 tipos de preguntas**: Verdadero/Falso, Opción múltiple, Completar y Flashcards
- **3 estrategias de aprendizaje**: Secuencial, Aleatoria y Repetición espaciada
- **Seguimiento de progreso** en tiempo real con estadísticas detalladas
- **Sistema de ranking** para comparar rendimiento entre usuarios
- **Importación de cursos** desde archivos JSON
- **Persistencia automática** con JPA/Hibernate sobre SQLite

## Arquitectura

```mermaid
graph TB
    View[view<br/>Swing] --> Controller[controller<br/>Login / Main]
    Controller --> Model[model<br/>Curso / Pregunta / Progreso]
    Controller --> Estrategia[estrategia<br/>Secuencial / Aleatoria / Espaciada]
    Controller --> DAO[dao<br/>JPA/Hibernate]
    DAO --> DB[(SQLite)]
```

El proyecto implementa el patrón MVC con capas bien definidas:

```
src/main/java/um/pds/
├── controller/    # Controladores MVC (Login, Main)
├── model/         # Entidades del dominio (Curso, Pregunta, Progreso, ...)
├── dao/           # Acceso a datos con JPA (CursoDAO, PreguntaDAO, ...)
├── estrategia/    # Strategy: aprendizaje secuencial, aleatorio y espaciado
├── view/          # Interfaces gráficas con Swing
└── util/          # Utilidades y helpers
```

**Patrones de diseño:** MVC, DAO, Factory, Strategy, Observer.

## Requisitos

- Java JDK 17+
- Maven 3.6+
- ~100 MB de espacio en disco

## Instalación y ejecución

```bash
# Clonar el repositorio
git clone https://github.com/jlgarciavalverde/Practicas-PDS.git
cd Practicas-PDS/Practicas-PDS-main/pdslearning

# Compilar
mvn clean compile

# Ejecutar
mvn exec:java -Dexec.mainClass="um.pds.Main"

# Ejecutar tests
mvn test
```

## Dependencias principales

| Librería | Versión | Uso |
|----------|---------|-----|
| Hibernate | 6.4.1 | ORM / JPA |
| SQLite JDBC | 3.x | Base de datos local |
| HikariCP | — | Pool de conexiones |
| Jackson | 2.x | Importación de cursos JSON |
| JUnit | 5.x | Testing |

## Documentación

- [`docs/use-cases.md`](Practicas-PDS-main/pdslearning/docs/use-cases.md) — 12 casos de uso completos
- Diagramas PlantUML en `pdslearning/`: modelo de dominio, relaciones y casos de uso

## Autores

Proyecto académico — **Universidad de Murcia**, asignatura **Procesos de Desarrollo de Software (PDS)**, curso 2024-2025.

- José Luis García Valverde
- Juan Botía López
- Josué Marín González

**Profesor:** Jesús Sánchez Cuadrado

## Licencia

MIT — ver [`LICENSE`](./LICENSE).
