# Sistema de Gestión de Cursos PDS Learning

## Información del Proyecto

**Profesor:** Jesús Sánchez Cuadrado  
**Alumnos:**
- José Luis García Valverde
- Juan Botía López  
- Josué Marín González

**Asignatura:** Procesos de Desarrollo de Software
**Universidad:** Universidad de Murcia

## Descripción del Proyecto

PDS Learning es un sistema de gestión de cursos de aprendizaje interactivo desarrollado en Java que permite a los usuarios crear, inscribirse y estudiar cursos con diferentes tipos de preguntas y estrategias de aprendizaje adaptativas.

### Objetivo Principal

El objetivo de esta aplicación es proporcionar una plataforma educativa completa que facilite el aprendizaje mediante:

- **Gestión de cursos**: Creación, edición y organización de contenido educativo
- **Sistema de preguntas diverso**: Múltiples tipos de evaluación (verdadero/falso, opción múltiple, completar, flashcards)
- **Estrategias de aprendizaje adaptativas**: Diferentes métodos para presentar el contenido (secuencial, aleatorio, repetición espaciada)
- **Seguimiento de progreso**: Estadísticas detalladas del aprendizaje del usuario
- **Sistema de ranking**: Comparación de rendimiento entre usuarios
- **Interfaz intuitiva**: Aplicación desktop con Swing para una experiencia de usuario fluida

### Características Principales

- ✅ **Autenticación de usuarios** con registro e inicio de sesión
- ✅ **Gestión de cursos** con categorías y niveles de dificultad
- ✅ **Sistema de preguntas** con 4 tipos diferentes
- ✅ **Estrategias de aprendizaje** personalizables
- ✅ **Seguimiento de progreso** en tiempo real
- ✅ **Estadísticas detalladas** de rendimiento
- ✅ **Sistema de ranking** por diferentes criterios
- ✅ **Importación de cursos** desde archivos JSON
- ✅ **Interfaz gráfica** moderna y responsive
- ✅ **Persistencia de datos** con JPA/Hibernate y SQLite

## Índice de Documentación

### 1. [Casos de Uso](docs/use-cases.md)
Documentación completa de los casos de uso del sistema, incluyendo:
- Flujos principales y alternativos
- Precondiciones y postcondiciones
- Manejo de errores y validaciones
- 12 casos de uso principales implementados

### 2. [Modelo de Dominio](domain-model.puml)
Diagrama PlantUML del modelo de dominio completo:
- Entidades principales del sistema
- Relaciones entre entidades
- Jerarquía de clases
- Patrones de diseño implementados

### 3. [Relaciones de Dominio](domain-relationships.puml)
Diagrama simplificado de las relaciones del dominio:
- Vista general de la arquitectura de datos
- Agrupación lógica de entidades
- Relaciones principales del sistema

### 4. [Casos de Uso - Diagrama](use-cases.puml)
Diagrama PlantUML de casos de uso:
- Actores del sistema
- Funcionalidades principales
- Relaciones entre casos de uso

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/
│   │   └── um/
│   │       └── pds/
│   │           ├── controller/    # Controladores MVC
│   │           ├── model/         # Entidades del dominio
│   │           ├── dao/           # Capa de acceso a datos
│   │           ├── estrategia/    # Estrategias de aprendizaje
│   │           ├── view/          # Interfaces gráficas
│   │           └── util/          # Utilidades y helpers
│   └── resources/                 # Recursos de la aplicación
└── test/                         # Pruebas unitarias
```

## Tecnologías Utilizadas

- **Java 17** - Lenguaje de programación principal
- **Swing** - Interfaz gráfica de usuario
- **JPA/Hibernate 6.4.1** - Persistencia de datos
- **SQLite** - Base de datos
- **Maven** - Gestión de dependencias
- **Jackson** - Procesamiento JSON
- **JUnit** - Testing
- **PlantUML** - Documentación de diagramas

## Requisitos del Sistema

- **Java JDK 17** o superior
- **Maven 3.6** o superior
- **Memoria RAM**: Mínimo 2GB recomendado
- **Espacio en disco**: 100MB para la aplicación y base de datos

## Instalación y Ejecución

### Prerrequisitos
1. Instalar Java JDK 17
2. Instalar Maven 3.6+

### Compilación
```bash
cd pdslearning
mvn clean compile
```

### Ejecución
```bash
mvn exec:java -Dexec.mainClass="um.pds.Main"
```

### Ejecutar Tests
```bash
mvn test
```

## Funcionalidades Implementadas

### Para Usuarios
- ✅ Registro e inicio de sesión
- ✅ Exploración de cursos disponibles
- ✅ Inscripción en cursos
- ✅ Estudio con estrategias adaptativas
- ✅ Consulta de estadísticas personales
- ✅ Visualización de ranking de usuarios
- ✅ Gestión de perfil personal

### Para Creadores de Contenido
- ✅ Creación de nuevos cursos
- ✅ Importación de cursos desde JSON
- ✅ Gestión de bloques de contenido
- ✅ Creación de diferentes tipos de preguntas

### Sistema de Aprendizaje
- ✅ **Estrategia Secuencial**: Preguntas en orden de aparición
- ✅ **Estrategia Aleatoria**: Preguntas en orden aleatorio
- ✅ **Estrategia de Repetición Espaciada**: Optimizada para retención

### Tipos de Preguntas
- ✅ **Verdadero/Falso**: Respuestas binarias
- ✅ **Opción Múltiple**: Selección de una o más opciones
- ✅ **Completar**: Respuestas de texto libre
- ✅ **Flashcards**: Preguntas de repaso rápido

## Base de Datos

El sistema utiliza SQLite como base de datos local, con las siguientes características:
- **Persistencia automática** con JPA/Hibernate
- **Migración automática** de esquemas
- **Pool de conexiones** con HikariCP
- **Transacciones** automáticas

## Patrones de Diseño Implementados

- **MVC (Model-View-Controller)**: Separación de responsabilidades
- **DAO (Data Access Object)**: Abstracción de acceso a datos
- **Factory**: Creación de objetos DAO
- **Strategy**: Estrategias de aprendizaje
- **Observer**: Actualización de estadísticas en tiempo real

## Contribución

Este proyecto fue desarrollado como parte de la asignatura de Procesos de Desarrollo de Software en la Universidad de Murcia.

### Autores
- **José Luis García Valverde** - Desarrollo principal y arquitectura
- **Juan Botía López** - Implementación de funcionalidades
- **Josué Marín González** - Testing y documentación

### Profesor
- **Jesús Sánchez Cuadrado** - Supervisión y dirección del proyecto

## Licencia

Este proyecto es parte del trabajo académico de la Universidad de Murcia y está destinado únicamente para fines educativos.

---

**Universidad de Murcia**  
**Procesos de Desarrollo de Software**  
**Curso 2024/2025**
