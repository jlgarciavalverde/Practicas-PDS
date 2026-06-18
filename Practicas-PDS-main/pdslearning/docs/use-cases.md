# Casos de Uso - Sistema PDS Learning

## Índice
1. [Registrarse](#registrarse)
2. [Iniciar Sesión](#iniciar-sesión)
3. [Explorar Cursos](#explorar-cursos)
4. [Inscribirse en un Curso](#inscribirse-en-un-curso)
5. [Estudiar un Curso](#estudiar-un-curso)
6. [Guardar y Salir de un Curso](#guardar-y-salir-de-un-curso)
7. [Consultar Perfil](#consultar-perfil)
8. [Consultar Estadísticas](#consultar-estadísticas)
9. [Consultar Ranking](#consultar-ranking)
10. [Importar Curso](#importar-curso)
11. [Crear Curso](#crear-curso)
12. [Cerrar Sesión](#cerrar-sesión)

---

## 1. Registrarse

### Descripción
Un usuario nuevo se registra en el sistema para poder acceder a los cursos de aprendizaje.

### Actor
Usuario no registrado

### Precondiciones
- El usuario no tiene una cuenta en el sistema
- El sistema está funcionando correctamente

### Flujo Principal
1. El usuario ejecuta la aplicación
2. El sistema muestra la pantalla de login
3. El usuario hace clic en "Registrarse"
4. El sistema muestra el formulario de registro
5. El usuario completa los campos:
   - Nombre real
   - Nombre de usuario
   - Correo electrónico
   - Contraseña
   - Confirmar contraseña
   - Fecha de nacimiento
   - Opción premium (opcional)
6. El usuario hace clic en "Registrarse"
7. El sistema valida los datos:
   - Todos los campos están completos
   - Las contraseñas coinciden
   - La contraseña tiene al menos 8 caracteres
   - El email tiene formato válido
   - El nombre de usuario no existe
   - El email no está registrado
8. El sistema crea la cuenta del usuario
9. El sistema muestra mensaje de éxito
10. El sistema redirige al usuario a la pantalla de login

### Flujos Alternativos

#### 1.1 Campos incompletos
- **Paso 6**: Si algún campo está vacío
- **Paso 7**: El sistema muestra error "Por favor, completa todos los campos"
- **Paso 8**: El flujo continúa en el paso 5

#### 1.2 Contraseñas no coinciden
- **Paso 6**: Si las contraseñas no coinciden
- **Paso 7**: El sistema muestra error "Las contraseñas no coinciden"
- **Paso 8**: El flujo continúa en el paso 5

#### 1.3 Contraseña muy corta
- **Paso 6**: Si la contraseña tiene menos de 8 caracteres
- **Paso 7**: El sistema muestra error "La contraseña debe tener al menos 8 caracteres"
- **Paso 8**: El flujo continúa en el paso 5

#### 1.4 Email inválido
- **Paso 6**: Si el email no tiene formato válido
- **Paso 7**: El sistema muestra error "El correo electrónico no es válido"
- **Paso 8**: El flujo continúa en el paso 5

#### 1.5 Usuario ya existe
- **Paso 6**: Si el nombre de usuario ya está en uso
- **Paso 7**: El sistema muestra error "El nombre de usuario ya está en uso"
- **Paso 8**: El flujo continúa en el paso 5

#### 1.6 Email ya registrado
- **Paso 6**: Si el email ya está registrado
- **Paso 7**: El sistema muestra error "El correo electrónico ya está registrado"
- **Paso 8**: El flujo continúa en el paso 5

### Postcondiciones
- Se crea una nueva cuenta de usuario en el sistema
- Se inicializan las estadísticas del usuario
- El usuario puede iniciar sesión con sus credenciales

---

## 2. Iniciar Sesión

### Descripción
Un usuario registrado accede al sistema usando sus credenciales.

### Actor
Usuario registrado

### Precondiciones
- El usuario tiene una cuenta válida en el sistema
- El sistema está funcionando correctamente

### Flujo Principal
1. El usuario ejecuta la aplicación
2. El sistema muestra la pantalla de login
3. El usuario ingresa su nombre de usuario
4. El usuario ingresa su contraseña
5. El usuario hace clic en "Iniciar Sesión"
6. El sistema valida las credenciales
7. El sistema inicia la sesión del usuario
8. El sistema muestra la vista principal con:
   - Panel de bienvenida
   - Menú lateral con opciones
   - Información del usuario

### Flujos Alternativos

#### 2.1 Credenciales incorrectas
- **Paso 6**: Si el usuario o contraseña son incorrectos
- **Paso 7**: El sistema muestra error "Usuario o contraseña incorrectos"
- **Paso 8**: El flujo continúa en el paso 3

#### 2.2 Error del sistema
- **Paso 6**: Si ocurre un error del sistema
- **Paso 7**: El sistema muestra error "Error al iniciar sesión: [mensaje]"
- **Paso 8**: El flujo continúa en el paso 3

### Postcondiciones
- El usuario está autenticado en el sistema
- Se inicia el temporizador de tiempo de estudio
- El usuario puede acceder a todas las funcionalidades

---

## 3. Explorar Cursos

### Descripción
El usuario visualiza los cursos disponibles en el sistema para inscribirse.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente
- Existen cursos disponibles en el sistema

### Flujo Principal
1. El usuario hace clic en "Explorar" en el menú lateral
2. El sistema muestra la sección de exploración de cursos
3. El sistema carga y muestra todos los cursos disponibles
4. Para cada curso se muestra:
   - Título del curso
   - Descripción
   - Categoría
   - Dificultad
   - Botón "Inscribirse"
5. El usuario puede ver los detalles de los cursos

### Flujos Alternativos

#### 3.1 No hay cursos disponibles
- **Paso 3**: Si no hay cursos en el sistema
- **Paso 4**: El sistema muestra mensaje "No hay cursos disponibles"

#### 3.2 Error al cargar cursos
- **Paso 3**: Si ocurre un error al cargar los cursos
- **Paso 4**: El sistema muestra mensaje de error

### Postcondiciones
- El usuario puede ver todos los cursos disponibles
- El usuario puede inscribirse en los cursos que desee

---

## 4. Inscribirse en un Curso

### Descripción
El usuario se inscribe en un curso para poder estudiarlo.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente
- El curso existe y está disponible
- El usuario no está inscrito en el curso

### Flujo Principal
1. El usuario navega a la sección "Explorar"
2. El usuario encuentra un curso de su interés
3. El usuario hace clic en "Inscribirse" en el curso
4. El sistema verifica que el usuario no esté inscrito
5. El sistema inscribe al usuario en el curso
6. El sistema crea un registro de progreso para el usuario
7. El sistema muestra mensaje "Te has inscrito en el curso: [título]"
8. El sistema actualiza la vista de cursos

### Flujos Alternativos

#### 4.1 Usuario ya inscrito
- **Paso 4**: Si el usuario ya está inscrito en el curso
- **Paso 5**: El sistema muestra error "Ya estás inscrito en este curso"
- **Paso 6**: El flujo termina

#### 4.2 Error al inscribirse
- **Paso 5**: Si ocurre un error durante la inscripción
- **Paso 6**: El sistema muestra error "Error al inscribirse en el curso: [mensaje]"
- **Paso 7**: El flujo termina

### Postcondiciones
- El usuario queda inscrito en el curso
- Se crea un registro de progreso para el usuario
- El curso aparece en "Mis Cursos"

---

## 5. Estudiar un Curso

### Descripción
El usuario estudia un curso en el que está inscrito, respondiendo preguntas según una estrategia de aprendizaje.

### Actor
Usuario autenticado e inscrito en el curso

### Precondiciones
- El usuario ha iniciado sesión correctamente
- El usuario está inscrito en el curso
- El curso tiene bloques de contenido y preguntas

### Flujo Principal
1. El usuario navega a "Mis Cursos"
2. El usuario encuentra el curso que desea estudiar
3. El usuario hace clic en "Continuar" en el curso
4. El sistema verifica que el usuario esté inscrito
5. El sistema muestra el diálogo de selección de estrategia
6. El usuario selecciona una estrategia de aprendizaje:
   - Secuencial
   - Aleatoria
   - Repetición Espaciada
7. El usuario hace clic en "Comenzar"
8. El sistema carga el curso con todas las preguntas
9. El sistema aplica la estrategia seleccionada
10. El sistema muestra la vista de estudio del curso
11. El sistema presenta la primera pregunta según la estrategia

### Flujos Alternativos

#### 5.1 Usuario no inscrito
- **Paso 4**: Si el usuario no está inscrito en el curso
- **Paso 5**: El sistema muestra diálogo "¿Deseas inscribirte en este curso?"
- **Paso 6**: Si el usuario acepta, se inscribe automáticamente
- **Paso 7**: Si el usuario cancela, el flujo termina

#### 5.2 Curso sin preguntas
- **Paso 8**: Si el curso no tiene preguntas
- **Paso 9**: El sistema muestra mensaje "Este curso no tiene preguntas disponibles"
- **Paso 10**: El flujo termina

#### 5.3 Error al cargar el curso
- **Paso 8**: Si ocurre un error al cargar el curso
- **Paso 9**: El sistema muestra mensaje de error
- **Paso 10**: El flujo termina

### Postcondiciones
- El usuario puede estudiar el curso
- Se aplica la estrategia de aprendizaje seleccionada
- El progreso se registra automáticamente

---

## 6. Guardar y Salir de un Curso

### Descripción
El usuario guarda su progreso y sale del modo de estudio de un curso.

### Actor
Usuario estudiando un curso

### Precondiciones
- El usuario está estudiando un curso activo
- Existe progreso para guardar

### Flujo Principal
1. El usuario está en la vista de estudio del curso
2. El usuario hace clic en "Guardar y Salir" o cierra la ventana
3. El sistema guarda automáticamente:
   - Preguntas respondidas
   - Respuestas del usuario
   - Bloques completados
   - Tiempo de estudio
   - Progreso general
4. El sistema actualiza las estadísticas del usuario
5. El sistema regresa a la vista principal
6. El sistema muestra el progreso actualizado en "Mis Cursos"

### Flujos Alternativos

#### 6.1 Sin progreso para guardar
- **Paso 3**: Si no hay progreso nuevo para guardar
- **Paso 4**: El sistema solo registra el tiempo de estudio
- **Paso 5**: El flujo continúa normalmente

#### 6.2 Error al guardar
- **Paso 3**: Si ocurre un error al guardar
- **Paso 4**: El sistema muestra mensaje de error
- **Paso 5**: El usuario puede intentar guardar nuevamente

### Postcondiciones
- El progreso del usuario se guarda en la base de datos
- Las estadísticas se actualizan
- El usuario regresa a la vista principal

---

## 7. Consultar Perfil

### Descripción
El usuario visualiza y edita su información personal y configuración de cuenta.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente

### Flujo Principal
1. El usuario hace clic en "Perfil" en el menú lateral
2. El sistema muestra la sección de perfil con:
   - Información personal actual
   - Configuración de cuenta
   - Estadísticas rápidas
3. El usuario puede ver su información:
   - Nombre real
   - Nombre de usuario
   - Email
   - Fecha de nacimiento
   - Estado premium
   - Fecha de registro
4. El usuario puede editar su información
5. El usuario hace clic en "Guardar Cambios"
6. El sistema valida los cambios
7. El sistema actualiza la información del usuario
8. El sistema muestra mensaje "Cambios guardados correctamente"

### Flujos Alternativos

#### 7.1 Datos inválidos
- **Paso 6**: Si los datos ingresados son inválidos
- **Paso 7**: El sistema muestra error con el mensaje específico
- **Paso 8**: El flujo continúa en el paso 4

#### 7.2 Error al guardar
- **Paso 7**: Si ocurre un error al guardar
- **Paso 8**: El sistema muestra error "Error al guardar cambios"
- **Paso 9**: El flujo continúa en el paso 4

### Postcondiciones
- La información del usuario se actualiza en el sistema
- Los cambios se reflejan inmediatamente en la interfaz

---

## 8. Consultar Estadísticas

### Descripción
El usuario visualiza sus estadísticas detalladas de aprendizaje y progreso.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente
- El usuario tiene estadísticas registradas

### Flujo Principal
1. El usuario hace clic en "Estadísticas" en el menú lateral
2. El sistema muestra la sección de estadísticas con:
   - Cursos completados
   - Respuestas correctas
   - Precisión general
   - Tiempo total de estudio
   - Racha actual
   - Racha máxima
3. El sistema muestra estadísticas en tiempo real
4. El usuario puede ver:
   - Tiempo de estudio por día
   - Progreso en cursos específicos
   - Rendimiento por categoría

### Flujos Alternativos

#### 8.1 Sin estadísticas
- **Paso 2**: Si el usuario no tiene estadísticas
- **Paso 3**: El sistema muestra valores en cero
- **Paso 4**: El sistema muestra mensaje "Aún no tienes estadísticas"

#### 8.2 Error al cargar estadísticas
- **Paso 2**: Si ocurre un error al cargar las estadísticas
- **Paso 3**: El sistema muestra mensaje de error

### Postcondiciones
- El usuario puede ver sus estadísticas completas
- Las estadísticas se actualizan en tiempo real

---

## 9. Consultar Ranking

### Descripción
El usuario visualiza el ranking de usuarios según diferentes criterios de rendimiento.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente
- Existen usuarios con estadísticas en el sistema

### Flujo Principal
1. El usuario hace clic en "Ranking" en el menú lateral
2. El sistema muestra la sección de ranking
3. El sistema presenta opciones de filtrado:
   - Por tiempo de estudio
   - Por cursos completados
   - Por respuestas correctas
   - Por precisión
4. El usuario selecciona un criterio de ranking
5. El sistema muestra la tabla de ranking con:
   - Posición
   - Nombre de usuario
   - Valor del criterio seleccionado
   - Detalles adicionales
6. El sistema resalta la posición del usuario actual
7. El usuario puede cambiar entre diferentes criterios

### Flujos Alternativos

#### 9.1 Sin datos de ranking
- **Paso 5**: Si no hay datos para mostrar
- **Paso 6**: El sistema muestra mensaje "No hay datos de ranking disponibles"

#### 9.2 Usuario no aparece en ranking
- **Paso 6**: Si el usuario no tiene suficientes datos
- **Paso 7**: El sistema muestra "No clasificado" en la posición del usuario

### Postcondiciones
- El usuario puede ver el ranking completo
- El usuario puede identificar su posición
- El usuario puede comparar su rendimiento con otros

---

## 10. Importar Curso

### Descripción
El usuario importa un curso desde un archivo JSON al sistema.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente
- El usuario tiene un archivo JSON válido con la estructura del curso

### Flujo Principal
1. El usuario hace clic en "Importar" en el menú lateral
2. El sistema muestra la sección de importación
3. El usuario arrastra y suelta el archivo JSON o hace clic en "Seleccionar Archivo"
4. El sistema valida el formato del archivo JSON
5. El sistema valida la estructura del curso:
   - Título
   - Descripción
   - Categoría
   - Dificultad
   - Bloques de contenido
   - Preguntas
6. El sistema importa el curso al sistema
7. El sistema asigna el curso al usuario como creador
8. El sistema muestra mensaje "Curso importado exitosamente: [título]"
9. El sistema actualiza la vista de cursos

### Flujos Alternativos

#### 10.1 Archivo inválido
- **Paso 4**: Si el archivo no es un JSON válido
- **Paso 5**: El sistema muestra error "Error en el formato del archivo: [mensaje]"
- **Paso 6**: El flujo termina

#### 10.2 Estructura inválida
- **Paso 5**: Si la estructura del curso es inválida
- **Paso 6**: El sistema muestra error "Error en la estructura del curso: [mensaje]"
- **Paso 7**: El flujo termina

#### 10.3 Error al importar
- **Paso 6**: Si ocurre un error durante la importación
- **Paso 7**: El sistema muestra error "Error al importar el curso: [mensaje]"
- **Paso 8**: El flujo termina

### Postcondiciones
- El curso se importa exitosamente al sistema
- El usuario aparece como creador del curso
- El curso está disponible para otros usuarios

---

## 11. Crear Curso

### Descripción
El usuario crea un nuevo curso desde cero en el sistema.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente

### Flujo Principal
1. El usuario hace clic en "Crear" en el menú lateral
2. El sistema muestra la sección de creación de cursos
3. El usuario completa el formulario:
   - Título del curso
   - Descripción
   - Categoría
   - Dificultad (Principiante, Intermedio, Avanzado)
4. El usuario hace clic en "Crear Curso"
5. El sistema valida los datos del curso
6. El sistema crea el curso en la base de datos
7. El sistema asigna el usuario como creador del curso
8. El sistema muestra mensaje "Curso creado exitosamente: [título]"
9. El sistema redirige a "Mis Cursos"

### Flujos Alternativos

#### 11.1 Datos inválidos
- **Paso 5**: Si los datos del curso son inválidos
- **Paso 6**: El sistema muestra error "Error al crear el curso: [mensaje]"
- **Paso 7**: El flujo continúa en el paso 3

#### 11.2 Error al crear
- **Paso 6**: Si ocurre un error al crear el curso
- **Paso 7**: El sistema muestra error "Error de Creación"
- **Paso 8**: El flujo continúa en el paso 3

### Postcondiciones
- Se crea un nuevo curso en el sistema
- El usuario aparece como creador del curso
- El curso aparece en "Mis Cursos"

---

## 12. Cerrar Sesión

### Descripción
El usuario cierra su sesión y sale del sistema.

### Actor
Usuario autenticado

### Precondiciones
- El usuario ha iniciado sesión correctamente
- El usuario está en la vista principal

### Flujo Principal
1. El usuario hace clic en "Cerrar Sesión" en el menú lateral
2. El sistema registra el tiempo total de la sesión
3. El sistema actualiza las estadísticas del usuario
4. El sistema guarda el progreso pendiente
5. El sistema cierra la ventana principal
6. El sistema muestra la pantalla de login

### Flujos Alternativos

#### 12.1 Cerrar ventana
- **Paso 1**: El usuario cierra la ventana directamente
- **Paso 2**: El sistema ejecuta el mismo flujo de cierre de sesión
- **Paso 3**: El flujo continúa normalmente

#### 12.2 Error al guardar
- **Paso 4**: Si ocurre un error al guardar el progreso
- **Paso 5**: El sistema muestra mensaje de advertencia
- **Paso 6**: El sistema continúa con el cierre

### Postcondiciones
- La sesión del usuario se cierra correctamente
- El tiempo de estudio se registra en las estadísticas
- El usuario regresa a la pantalla de login
- El sistema está listo para una nueva sesión 