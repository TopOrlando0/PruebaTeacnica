# Prueba Técnica - Spring Boot REST API

Este proyecto es una **API REST** desarrollada en **Java** usando **Spring Boot**. Fue creado como parte de una prueba técnica para demostrar conocimientos en desarrollo backend, manejo de base de datos, pruebas y consumo de APIs.

---

## Tecnologías

- **Lenguaje:** Java 21  
- **Framework:** Spring Boot 3  
- **Persistencia:** JPA / Hibernate  
- **Base de Datos:** MySQL / Oracle  
- **Construcción y dependencias:** Maven  
- **Control de versiones:** Git / GitHub  
- **Testing:** JUnit, Mockito  
- **Frontend (opcional):** Angular  

---

## Funcionalidades

- Gestión de usuarios (crear, leer, actualizar, eliminar)  
- Uso de DTOs para separar la capa de persistencia de la API  
- Integración con base de datos  
- Pruebas unitarias y de integración  
- Documentación de API con Springdoc/OpenAPI  

---

## Estructura del proyecto
prueba-tecnica/
├─ src/
│ ├─ main/
│ │ ├─ java/com/chakray/prueba/ # Código Java principal
│ │ └─ resources/
│ │ └─ application.properties # Configuración del proyecto
│ └─ test/ # Pruebas unitarias y de integración
├─ pom.xml # Dependencias y configuración Maven
├─ README.md # Documentación del proyecto
└─ .gitignore # Archivos ignorados por Git

---

## Instalación y ejecución

1. Clonar el repositorio:
```bash
git clone https://github.com/TopOrlando0/PruebaTeacnica.git
cd PruebaTeacnica
```

2. Configurar la base de datos en application.properties:
spring.datasource.url=jdbc:mysql://localhost:3306/nombre_bd
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña

3. Construir y ejecutar el proyecto:
mvn clean install
mvn spring-boot:run

4. Probar la API usando Postman o el navegador:
GET http://localhost:7574/users

Licencia

Este proyecto es solo para fines de prueba técnica y no tiene licencia específica.





