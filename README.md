# Kata 4 — Creación de un servicio web con Javalin

## Objetivo
Implementación de un servicio web en Java utilizando **Javalin** y **Gson** para gestionar tareas (`Task`), aplicando la arquitectura de **puertos y adaptadores**: el modelo y los casos de uso permanecen libres de dependencias de Javalin y Gson, mientras que el adaptador HTTP traduce las peticiones y respuestas JSON.

## Dependencias y versión de JDK
- **JDK:** 26
- **Gestor de proyecto:** Maven
- **Dependencias:**
    - `io.javalin:javalin:6.7.0`
    - `com.google.code.gson:gson:2.13.1`
    - `org.slf4j:slf4j-simple:2.0.17`
    - `org.junit.jupiter:junit-jupiter:6.1.3` (para realización de tests)
    - `org.apache.maven.plugins:maven-surefire-plugin:3.5.3`

## Estructura del proyecto
```text
src/
├── main/
│   └── java/software/ulpgc/kata4/
│       ├── Main.java                       # Composition Root: ensambla dependencias, precarga 2 tareas y arranca el servidor
│       ├── model/
│       │   └── Task.java                   # Entidad de dominio (record inmutable, Java puro)
│       ├── control/
│       │   ├── TaskRepository.java         # Puerto de salida (contrato de persistencia)
│       │   └── TaskService.java            # Casos de uso y validaciones del dominio
│       └── io/
│           ├── InMemoryTaskRepository.java # Adaptador de salida (almacenamiento en memoria)
│           └── TaskWebService.java         # Adaptador de entrada (rutas Javalin + JSON con Gson)
└── test/
    └── java/software/ulpgc/kata4/
        └── TaskServiceTest.java            # Pruebas unitarias independientes del servidor HTTP
```

## Cómo compilar y ejecutar

### Desde IntelliJ IDEA
1. Abra el proyecto Maven y recarga las dependencias (`Reload All Maven Projects`).
2. Ejecute `TaskServiceTest` para lanzar las pruebas unitarias del dominio.
3. Ejecute `software.ulpgc.kata4.Main` para arrancar el servidor en `http://localhost:7070` (arranca con 2 tareas de ejemplo precargadas).

### Desde línea de comandos (Maven)
Solo si dispone de Maven su máquina:
```bash
mvn test
mvn compile
```

## Características de configuración HTTP (puerto `7070`)

Todas las respuestas con cuerpo utilizan `Content-Type: application/json`.

| Método | Ruta | Descripción | Códigos de respuesta |
| :--- | :--- | :--- | :--- |
| `GET` | `/tasks` | Devuelve la lista de todas las tareas | `200 OK` |
| `GET` | `/tasks/{id}` | Devuelve la tarea con el `id` indicado | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `POST` | `/tasks` | Crea una nueva tarea (`title`, `completed`) | `201 Created`, `400 Bad Request` |
| `PUT` | `/tasks/{id}` | Reemplaza los datos de una tarea existente | `200 OK`, `400 Bad Request`, `404 Not Found` |

### Ejemplos reproducibles con `curl`

#### 1. Listar tareas (`GET /tasks`)
```bash
curl.exe -i http://localhost:7070/tasks
```
Respuesta esperada (`200 OK`):
```json
[
  {"id":1,"title":"Review Javalin documentation","completed":true},
  {"id":2,"title":"Verify HTTP endpoints with curl","completed":false}
]
```

#### 2. Consultar una tarea existente (`GET /tasks/1`)
```bash
curl.exe -i http://localhost:7070/tasks/1
```
Respuesta esperada (`200 OK`):
```json
{"id":1,"title":"Review Javalin documentation","completed":true}
```

#### 3. Crear una tarea válida (`POST /tasks`)
```bash
curl.exe --% -i -X POST http://localhost:7070/tasks -H "Content-Type: application/json" -d "{\"title\":\"Practice Kata 4\",\"completed\":false}"
```
Respuesta esperada (`201 Created`):
```json
{"id":3,"title":"Practice Kata 4","completed":false}
```

#### 4. Actualizar una tarea existente (`PUT /tasks/3`)
```bash
curl.exe --% -i -X PUT http://localhost:7070/tasks/3 -H "Content-Type: application/json" -d "{\"title\":\"Practice Kata 4\",\"completed\":true}"
```
Respuesta esperada (`200 OK`):
```json
{"id":3,"title":"Practice Kata 4","completed":true}
```

#### 5. Entrada inválida — título vacío (`POST /tasks`)
```bash
curl.exe --% -i -X POST http://localhost:7070/tasks -H "Content-Type: application/json" -d "{\"title\":\"   \",\"completed\":false}"
```
Respuesta esperada (`400 Bad Request`):
```json
{"error":"Task title must not be blank"}
```

#### 6. Recurso inexistente (`GET /tasks/999`)
```bash
curl.exe -i http://localhost:7070/tasks/999
```
Respuesta esperada (`404 Not Found`):
```json
{"error":"Task not found with id: 999"}
```

## Verificación y pruebas realizadas
- **Pruebas unitarias (`TaskServiceTest`):** verifican `TaskService` sin arrancar Javalin ni usar Gson (creación, listado, consulta por ID, actualización, rechazo de título nulo o vacío y error ante ID inexistente).
- **Verificación HTTP manual:** ejecutar los comandos `curl` anteriores sobre `http://localhost:7070` comprobando el código HTTP, la cabecera `Content-Type: application/json`, el cuerpo JSON y la persistencia en memoria tras `POST` y `PUT`.

## Vídeo explicativo
- **Enlace al vídeo:** **_https://enlace.com_**
