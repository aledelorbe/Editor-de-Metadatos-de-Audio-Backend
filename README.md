# Editor de metadatos de audio (Backend)

Este proyecto consiste en el desarrollo de un **backend** para gestionar información relacionada con archivos de audio. Está construido con **Spring Boot** y proporciona una **API REST** que permite: subir archivos de audio y visualizar sus metadatos, subir imágenes para cambiar la portada del álbum y modificar los metadatos de los archivos de audio.  
Entre los metadatos que se pueden modificar se incluyen: nombre del artista o grupo, título de la canción, nombre del álbum, imagen del álbum, letra de la canción, número de pista, año de lanzamiento y género.

## Tecnologías utilizadas

- **Java**: Lenguaje de programación principal. Para este proyecto en específico se utilizó el `JDK 17`.
- **Spring Boot**: Framework para construir aplicaciones Java. Particularmente en este proyecto se utiliza la versión `3.5.5`.
  - **Manejo de Excepciones**.
  - **Eventos de ciclo de vida**.
  - **Programación Orientada a Aspectos (POA)**.
- **Maven**: Para la gestión de dependencias y construcción del proyecto.
- **MongoDB**: Base de datos NoSQL usada para almacenar.
- **Postman**: Para simular ser un cliente que hace peticiones al servidor y probar los endpoints.
- **JUnit**: Framework de pruebas unitarias utilizado para verificar el correcto funcionamiento de los métodos.
- **Mockito**: Framework de mocking usado para simular dependencias y facilitar las pruebas unitarias en aislamiento.
- **Jaudiotagger**: Librería usada para leer, escribir y editar los metadatos de archivos de audio.
- **Swagger / OpenAPI**: Herramienta para documentar y probar los endpoints de la API de forma interactiva.

### EndPoints

Rutas organizadas para interactuar con los archivos de audio. Operaciones soportadas:

- **Audio**:
  - Subir archivos de audio y devolver sus metadatos.
  - Subir imágenes.
  - Actualizar los metadatos de un archivo de audio previamente cargado.
  - Descargar archivos de audio con los nuevos metadatos.

### Programación Orientada a Aspectos (POA)

- La clase `AudioAspect` incluye métodos que interceptan, antes de su ejecución, al método encargado de cambiar los metadatos de los archivos de audio. Su objetivo es eliminar los espacios en blanco al inicio y al final de los atributos **title**, **artist**, **album**, **year**, **genre**, **track_number** y **lyrics**.

### Gestor de base de datos

- Integración con MongoDB para la manipulación de datos.
- La base de datos NoSQL cuenta con una colección que gestiona la información de los recursos que se han subido a la aplicación.

### Patrones de diseño

- Se emplea el patrón de diseño arquitectónico conocido como **MVC**, para separar en diferentes capas el código del proyecto.
- Se utilizan **DTOs (Data Transfer Objects)** para transferir datos entre las capas de manera estructurada y desacoplada.

### Manejo de excepciones

El manejo de excepciones se implementa con clases personalizadas que permiten capturar los errores y generar mensajes personalizados, especificando la restricción violada y su motivo.

- `FileNotProvidedException`: Excepción producida cuando el usuario no ha subido algún archivo.
- `AudioProcessingException`: Excepción producida cuando al procesar el archivo de audio ocurre algún tipo de error.
- `FileSaveException`: Excepción producida cuando ocurre algún problema al guardar un archivo en el almacenamiento.

### Eventos del ciclo de vida

- Cada vez que se guarda la información de un recurso, se establecerá automáticamente el valor para el campo `createdAt` de ese mismo registro.

## Estructura del proyecto

### Código fuente de la aplicación

- `aop/`: Carpeta donde se almacenan las clases que manejan la lógica relacionada con la programación orientada a aspectos.
- `controllers/`: Carpeta donde se almacenan las clases que manejan las solicitudes HTTP y definen los endpoints de la API.
- `services/`: Carpeta donde se almacenan las clases que contienen el código relacionado con la lógica de negocio.
- `repositories/`: Carpeta donde se almacenan las interfaces que permiten el manejo de datos.
- `entities/`: Carpeta donde se almacenan las clases que se mapean con sus respectivas tablas en la base de datos.
- `exceptions/`: Carpeta donde se almacenan las clases que representan las excepciones personalizadas.
- `dtos/`: Carpeta donde se almacenan las clases que definen objetos de transferencia de datos (DTO), los cuales permiten estructurar la información que viaja entre la API, la lógica de negocio y el cliente.
- `jobs/`: Carpeta donde se almacenan las clases que definen y ejecutan tareas programadas o procesos en segundo plano.
- `events/`: Carpeta donde se almacenan las clases que manejan acciones antes o después de realizar alguna de las operaciones CRUD.

### Código de pruebas

- `controllers/`: Contiene las clases de prueba que validan el comportamiento de los métodos en los controladores del código fuente.
- `services/`: Incluye las clases de prueba dedicadas a verificar el correcto funcionamiento de los métodos dentro de los servicios de la aplicación.
- `data/`: Almacena clases con datos simulados (mock data) utilizados durante la ejecución de las pruebas.
- `integrations/`: Contiene las clases de prueba que validan el comportamiento completo de los controladores (tests de integración).
- `resources/`: Almacena los datos en formato JSON utilizados como insumos para las pruebas de integración.

## Futuras mejoras

- Actualmente, los archivos de audio así como las imágenes del álbum se almacenan en el disco local; se planea que en la versión de producción estos archivos se almacenen en el servicio S3 de Amazon.
- Dockerizar.
- Implmentar rate limiting
- Despliegue en AWS.

## Demo

Puedes ver una demo del proyecto en el siguiente enlace: [Editor_de_metadatos_de_audio_(Backend)](Editor_de_metadatos_de_audio_(Backend)).

----

# Audio Metadata Editor (Backend)

This project consists of the development of a **backend** to manage information related to audio files. It is built with **Spring Boot** and provides a **REST API** that allows: uploading audio files and viewing their metadata, uploading images to change the album cover, and modifying the metadata of audio files.  
The metadata that can be modified includes: artist or group name, song title, album name, album image, lyrics, track number, release year, and genre.

## Technologies Used

- **Java**: Main programming language. For this specific project, `JDK 17` was used.
- **Spring Boot**: Framework for building Java applications. In this project, version `3.5.5` is used.
  - **Exception Handling**
  - **Lifecycle Events**
  - **Aspect-Oriented Programming (AOP)**
- **Maven**: For dependency management and project building.
- **MongoDB**: NoSQL database used for storage.
- **Postman**: To simulate a client making requests to the server and testing endpoints.
- **JUnit**: Unit testing framework used to verify the correct functioning of methods.
- **Mockito**: Mocking framework used to simulate dependencies and facilitate isolated unit testing.
- **Jaudiotagger**: Library used to read, write, and edit audio file metadata.
- **Swagger / OpenAPI**: Tool to document and interactively test the API endpoints.

### EndPoints

Routes organized to interact with audio files. Supported operations:

- **Audio**:
  - Upload audio files and return their metadata.
  - Upload images.
  - Update the metadata of a previously uploaded audio file.
  - Download audio files with the updated metadata.

### Aspect-Oriented Programming (AOP)

- The `AudioAspect` class includes methods that intercept, before execution, the method responsible for changing the metadata of audio files. Its purpose is to remove leading and trailing whitespace from the attributes **title**, **artist**, **album**, **year**, **genre**, **track_number**, and **lyrics**.

### Database Management

- Integration with MongoDB for data manipulation.
- The NoSQL database contains a collection that manages the information of resources uploaded to the application.

### Design Patterns

- The architectural design pattern **MVC** is used to separate the code into different layers.
- **DTOs (Data Transfer Objects)** are used to transfer data between layers in a structured and decoupled way.

### Exception Handling

Exception handling is implemented with custom classes that capture errors and generate personalized messages specifying the violated constraint and its reason.

- `FileNotProvidedException`: Exception thrown when the user has not uploaded a file.
- `AudioProcessingException`: Exception thrown when an error occurs while processing the audio file.
- `FileSaveException`: Exception thrown when an issue occurs while saving a file to storage.

### Lifecycle Events

- Each time resource information is saved, the value for the `createdAt` field of that record is automatically set.

## Project Structure

### Application Source Code

- `aop/`: Folder storing classes that handle logic related to aspect-oriented programming.
- `controllers/`: Folder storing classes that handle HTTP requests and define API endpoints.
- `services/`: Folder storing classes containing business logic code.
- `repositories/`: Folder storing interfaces that allow data management.
- `entities/`: Folder storing classes mapped to their respective database tables.
- `exceptions/`: Folder storing classes representing custom exceptions.
- `dtos/`: Folder storing classes defining data transfer objects (DTOs), which structure information flowing between the API, business logic, and client.
- `jobs/`: Folder storing classes defining and executing scheduled tasks or background processes.
- `events/`: Folder storing classes that handle actions before or after performing CRUD operations.

### Test Code

- `controllers/`: Contains test classes validating the behavior of methods in the source code controllers.
- `services/`: Includes test classes dedicated to verifying the correct functioning of methods within the application services.
- `data/`: Stores classes with mock data used during test execution.
- `integrations/`: Contains test classes validating the full behavior of controllers (integration tests).
- `resources/`: Stores data in JSON format used as input for integration tests.

## Future Improvements

- Currently, audio files as well as album images are stored locally; in the production version, these files are planned to be stored on Amazon S3.
- Dockerization.
- Deployment on AWS.

## Demo

You can view a demo of the project at the following link: [Audio_Metadata_Editor_(Backend)](Audio_Metadata_Editor_(Backend)).
