# SIGRES
### Sistema de Gestión, Registro y Seguimiento

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Framework-green)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Maven](https://img.shields.io/badge/Maven-Build-red)

## Descripción del proyecto

SIGRES es un sistema web desarrollado para gestionar y controlar los préstamos de recursos escolares. Su finalidad es digitalizar el registro de los elementos prestados a docentes y alumnos, facilitando el seguimiento de cada préstamo y la organización de las devoluciones.

## Objetivo general

Desarrollar una herramienta digital que permita mejorar la administración, el registro y el seguimiento de los recursos escolares, contribuyendo a una gestión más ordenada y eficiente.

## Funcionalidades principales

- **Registro de préstamos:** permite registrar los datos de docentes y alumnos, la fecha y los elementos prestados.
- **Reconocimiento por voz:** facilita el ingreso de información mediante comandos de voz.
- **Gestión de estados:** permite identificar los préstamos pendientes y las devoluciones realizadas.
- **Códigos QR:** permite generar y escanear códigos QR para facilitar el seguimiento de los préstamos.
- **Observaciones:** permite registrar observaciones e incidencias relacionadas con los préstamos.
- **Exportación a Excel:** facilita la descarga de los registros para su consulta y organización.
- **Autenticación:** incorpora un acceso protegido al sistema.

## Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java 17 | Lenguaje de programación |
| Spring Boot | Desarrollo del servidor y la aplicación web |
| Maven | Gestión de dependencias |
| MySQL | Base de datos |
| Spring Data JPA | Persistencia de datos |
| Hibernate | Mapeo objeto-relacional |
| Thymeleaf | Integración de vistas web |
| HTML | Estructura de las páginas |
| CSS | Diseño y estilos |
| JavaScript | Funcionalidades e interactividad |
| Bootstrap 5.3.3 | Diseño adaptable |
| ZXing | Generación y lectura de códigos QR |
| Apache POI | Exportación de datos a Excel |
| Spring Security | Seguridad y autenticación |

## Estructura del proyecto

```text
SIGRES/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── DemoApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── js/
│   │       └── templates/
│   └── test/
├── .gitignore
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## Requisitos para ejecutar el proyecto

- Java JDK 17.
- MySQL Server.
- Visual Studio Code u otro entorno compatible con Java.
- Maven (se incluye el Maven Wrapper).

## Instalación y ejecución

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/Valeria-Rivera/SIGRES.git
   ```

2. Configurar la conexión a la base de datos MySQL mediante `application.properties`, utilizando las credenciales locales correspondientes.

3. Abrir el proyecto en Visual Studio Code.

4. Ejecutar la clase principal `DemoApplication`.

5. Abrir el navegador e ingresar a:

   ```text
   http://localhost:8080/
   ```

## Control de versiones

El código fuente del proyecto se encuentra alojado en GitHub, utilizando Git para el seguimiento de cambios y el control de versiones.

## Institución

**IES N.º 6 – Perico, Jujuy**

Profesorado de Educación Secundaria en Informática.

**Proyecto académico – 2026**
