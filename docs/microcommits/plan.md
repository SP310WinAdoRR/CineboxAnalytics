# Plan de microcommits de CineBox Analytics

Las fechas del 28 y 29 de noviembre de 2026 se asignaron a los lotes de trabajo existentes. La fecha de autor de Git refleja esa distribución retrospectiva. La fecha de registro refleja cuándo se creó cada commit. El 30 corresponde al trabajo propuesto para Andrés Carvajal. El objetivo es **12 de 24 microcommits por integrante (50/50)**. Actualmente hay 12 commits con la identidad `toby arc` y los 12 de Andrés están pendientes.

```mermaid
flowchart TD
  D28["28 nov · Base y API de catálogo y perfiles"] --> D29["29 nov · Sistema completo y pruebas"]
  D29 --> D30["30 nov · Validación y entrega con Andrés"]
  D28 --- A["01–06 · Configuración, SQL, películas y usuarios"]
  D29 --- B["07–12 · Reseñas, listas, directores, web, pruebas y documentación"]
  D30 --- C["A01–A06 · Instalación y pruebas automatizadas"]
  D30 --- E["A07–A12 · Evidencias, informe y sustentación"]
```

## Microcommits de la primera parte

| Orden | Fecha de autor asignada | Mensaje | Bitácora |
| --- | --- | --- | --- |
| 01 | 28 nov, 09:00 | `Configura Spring Boot y PostgreSQL` | [Detalle](COMMIT_01_CHORE_CONFIGURAR_SPRING_BOOT_Y_JDBC.md) |
| 02 | 28 nov, 10:15 | `Crea las tablas del modelo relacional` | [Detalle](COMMIT_02_FEAT_INCORPORAR_ESQUEMA_RELACIONAL_DEL_AVANCE_2.md) |
| 03 | 28 nov, 11:00 | `Carga los datos de prueba` | [Detalle](COMMIT_03_FEAT_CARGAR_DATOS_SEMILLA_DE_CINEBOX.md) |
| 04 | 28 nov, 14:00 | `Incorpora procedimientos y triggers` | [Detalle](COMMIT_04_FEAT_ACTIVAR_PROCEDIMIENTOS_Y_TRIGGERS_DE_NEGOCIO.md) |
| 05 | 28 nov, 16:00 | `Publica el catálogo y el ranking de películas` | [Detalle](COMMIT_05_FEAT_EXPONER_CRUD_DE_PELICULAS_CATALOGO_Y_RANKING.md) |
| 06 | 28 nov, 18:00 | `Gestiona usuarios, planes y favoritas` | [Detalle](COMMIT_06_FEAT_GESTIONAR_USUARIOS_SUSCRIPCIONES_Y_FAVORITAS.md) |
| 07 | 29 nov, 09:00 | `Agrega la gestión de reseñas` | [Detalle](COMMIT_07_FEAT_HABILITAR_CRUD_Y_FILTRO_DE_RESENAS.md) |
| 08 | 29 nov, 10:30 | `Guarda las listas en una transacción` | [Detalle](COMMIT_08_FEAT_COMPLETAR_CRUD_Y_TRANSACCION_DE_LISTAS.md) |
| 09 | 29 nov, 12:00 | `Agrega la gestión de directores` | [Detalle](COMMIT_09_FEAT_EXPONER_CRUD_DE_DIRECTORES.md) |
| 10 | 29 nov, 15:00 | `Integra la interfaz web` | [Detalle](COMMIT_10_FEAT_INTEGRAR_LA_INTERFAZ_WEB_MODULAR.md) |
| 11 | 29 nov, 17:00 | `Comprueba la API y el rollback` | [Detalle](COMMIT_11_TEST_VERIFICAR_CRUD_TRIGGERS_Y_ROLLBACK.md) |
| 12 | 29 nov, 19:00 | `Documenta la instalación y el modelo` | [Detalle](COMMIT_12_DOCS_DOCUMENTAR_EL_SISTEMA_Y_EL_PLAN_DE_MICROCOMMITS.md) |

## Microcommits propuestos para Andrés Carvajal

| Orden | Fecha | Mensaje propuesto | Cambio verificable |
| --- | --- | --- | --- |
| A01 | 30 nov | `Automatiza la instalación en una base de pruebas` | Agregar un comando que ejecute los scripts 01–04 sobre una base vacía de pruebas. Comprobar que se crean las 17 tablas, la vista, los índices y los datos semilla. |
| A02 | 30 nov | `Comprueba solicitudes con formato inválido` | Agregar casos de JSON mal formado, tipos incorrectos y cuerpos ausentes. Comprobar el código 400 y la estructura del mensaje de error. |
| A03 | 30 nov | `Verifica recursos ausentes y conflictos de integridad` | Comprobar el 404 al editar un ID ausente y el 409 por duplicar un correo durante una actualización. Verificar que el registro original conserva sus datos. |
| A04 | 30 nov | `Comprueba el rollback con películas repetidas` | Enviar una lista con IDs repetidos. Verificar el 409 por clave compuesta y comparar cabeceras y detalles antes y después del intento. |
| A05 | 30 nov | `Verifica altas concurrentes de favoritas` | Ejecutar dos altas concurrentes con una sola posición libre. Verificar cuatro favoritas al final y el rechazo de la operación restante. |
| A06 | 30 nov | `Automatiza los recorridos principales del navegador` | Agregar una prueba de navegador para buscar una película, publicar una reseña y crear una lista desde la interfaz. |
| A07 | 30 nov | `Documenta la evidencia del rollback en la interfaz` | Documentar la creación exitosa y el fallo en la segunda película. Adjuntar capturas de los códigos 201 y 409 y las consultas de antes y después. |
| A08 | 30 nov | `Explica las consultas y los índices del catálogo` | Documentar el resultado de la vista y del ranking. Usar EXPLAIN para justificar los dos índices y explicar el plan observado con los datos semilla. |
| A09 | 30 nov | `Valida el diagrama relacional frente al SQL` | Contrastar las 17 tablas, claves y cardinalidades con el DDL. Corregir el diagrama o su leyenda si aparece una discrepancia. |
| A10 | 30 nov | `Completa los casos de uso del informe` | Redactar al menos diez casos de uso con actor y objetivo. Vincularlos a funcionalidades y endpoints comprobados. |
| A11 | 30 nov | `Revisa la instalación y documenta los roles` | Revisar la instalación del README desde un clon limpio, documentar los roles acordados y registrar los resultados. |
| A12 | 30 nov | `Prepara el guion de sustentación` | Preparar el orden de la demo y las consultas que se ejecutarán. Incluir CRUD, auditoría, rollback y una explicación de los bloqueos. |

Cada cambio lleva archivos, justificación y resultados comprobados. Andrés crea sus propios commits desde su configuración de Git.
