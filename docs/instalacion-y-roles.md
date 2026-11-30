# Verificación de instalación y roles

1. Clonar la rama principal y seguir las instrucciones del README sobre una base vacía.
2. Registrar la versión de Java, Maven y PostgreSQL utilizadas.
3. Confirmar que la API y la interfaz arrancan y que se ven las películas de prueba.
4. Corregir en el README los pasos que hayan requerido cambios y añadir los roles acordados por el equipo.

| Integrante | Responsabilidades acordadas |
| --- | --- |
| Andrés Felipe Carvajal Forero (`afcarvajal29`) | Automatización de base de pruebas, scripts de verificación HTTP/concurrencia/navegador, análisis `EXPLAIN`, validación del modelo SQL, casos de uso y guion de sustentación (commits A01–A12). |
| Juan David Córdoba Aguirre (`toby arc`) | Configuración de Spring Boot y JDBC, esquema relacional, datos semilla, procedimientos/triggers, API REST, interfaz web modular y pruebas base (commits 01–12). |

## Resultado de la instalación

- **PostgreSQL**: Verificado en PostgreSQL `18.6` (Windows x64) mediante `scripts/preparar_bd_pruebas.sh` sobre una base vacía (`17` tablas, `1` vista, `2` índices adicionales, `25` películas, `22` listas y `105` detalles).
- **Java / Maven**: Pendiente de arranque en vivo en un equipo con JDK 17+ y Maven instalados (`mvn -f cinebox-api/pom.xml spring-boot:run`).
