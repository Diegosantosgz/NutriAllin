# FASE DE PLANIFICACIÓN DEL PROYECTO

# Objetivos del proyecto

Los objetivos principales del proyecto NutriAllin son los siguientes:

- Crear una aplicación de escritorio orientada a nutricionistas y dietistas.
- Permitir la gestión de pacientes mediante un sistema CRUD.
- Registrar datos personales, consultas, mediciones y planes dietéticos.
- Facilitar la organización y seguimiento de la evolución de cada paciente.
- Diseñar una interfaz sencilla, clara e intuitiva.
- Implementar un sistema de inicio de sesión para proteger la información.
- Almacenar toda la información en una base de datos local SQLite.
- Incorporar exportación e importación de copias de seguridad protegidas con contraseña.
- Incorporar una sincronización opcional en la nube mediante Supabase para guardar y restaurar copias de seguridad, incluyendo sincronización automática configurable cada 15 minutos.

---

# Guía de planificación del proyecto

## Metodología

Se utilizará una metodología incremental, comenzando primero con las funcionalidades más básicas del proyecto e incorporando nuevas características progresivamente.

Primero se desarrollarán las partes principales de la aplicación, como la estructura del proyecto, el inicio de sesión, la gestión de pacientes y la conexión con la base de datos. Una vez funcionando correctamente, se añadirán nuevas funcionalidades como consultas, mediciones, recetas, planes dietéticos, agenda, generación de documentos y sincronización opcional en la nube.

Esta metodología permite trabajar de forma organizada, probar cada bloque de la aplicación de manera independiente y corregir errores durante el desarrollo sin afectar al resto del proyecto.

---

# Fases planificadas

- Análisis inicial y estudio de necesidades.
- Diseño de la aplicación y elaboración de diagramas.
- Configuración del entorno y de la base de datos SQLite.
- Desarrollo del sistema de login, registro y recuperación de contraseña.
- Desarrollo del CRUD de pacientes y ficha completa.
- Registro de consultas, mediciones y datos clínicos.
- Desarrollo de recetas y planes dietéticos.
- Desarrollo de agenda, alimentos, suplementos y configuración.
- Generación de documentación en PDF y documento editable.
- Integración de copias de seguridad locales y sincronización opcional con Supabase.
- Realización de pruebas y corrección de errores.
- Elaboración de la documentación final.



## Fase 1: Análisis inicial y estudio de necesidades

Se analizarán las necesidades del proyecto, el problema que se quiere resolver y el tipo de usuario al que va dirigida la aplicación.

Tareas:

- Identificar el problema principal que resuelve la aplicación.
- Definir el perfil de usuario al que va dirigida.
- Analizar necesidades funcionales y no funcionales.

Recursos hardware/software:

- Ordenador personal
- Navegador web
- Visual Studio Code

Duración:

- 12 horas

---

## Fase 2: Diseño de la aplicación y diagramas

Se realizará el diseño general de la aplicación, definiendo la estructura de pantallas, la organización de la información, los diagramas principales y la apariencia visual de la interfaz.

Tareas:

- Diseñar la estructura general de pantallas.
- Elaborar diagramas principales del proyecto.
- Definir la organización visual de la interfaz.

Recursos hardware/software:

- Visual Studio Code
- SceneBuilder
- Draw.io

Duración:

- 18 horas

---

## Fase 3: Configuración del entorno y base de datos

Se instalarán y configurarán las herramientas necesarias para el desarrollo del proyecto. También se creará la base de datos SQLite, se definirá su estructura inicial y se preparará la conexión mediante JDBC.

Tareas:

- Configurar Java, JavaFX y librerías externas.
- Crear la estructura inicial de SQLite.
- Preparar la conexión mediante JDBC.


Recursos hardware/software:

- Visual Studio Code
- Java
- JavaFX
- SQLite
- JDBC

Duración:

- 14 horas

---

## Fase 4: Login, registro y recuperación de contraseña

Se implementará el sistema de registro, inicio de sesión y recuperación de contraseña, incluyendo el almacenamiento seguro de contraseñas mediante hash.

Tareas:

- Implementar registro e inicio de sesión.
- Aplicar hash a las contraseñas.
- Integrar recuperación de contraseña con Supabase Auth.

Recursos hardware/software:

- Java
- JavaFX
- SQLite

Duración:

- 18 horas

---

## Fase 5: Sesión de usuario y separación de datos por cuenta

Se desarrollará la gestión de sesión activa para que cada profesional trabaje únicamente con sus propios datos dentro de la aplicación.

Tareas:

- Crear la gestión de sesión activa.
- Asociar los datos al usuario conectado.
- Evitar que una cuenta acceda a datos de otra.

Recursos hardware/software:

- Java
- JavaFX
- SQLite
- JDBC

Duración:

- 10 horas

---

## Fase 6: Gestión de pacientes y ficha completa

Se desarrollará el sistema de gestión de pacientes, permitiendo crear, modificar, eliminar, buscar y visualizar pacientes desde la aplicación. También se implementará la ficha completa del paciente.

Tareas:

- Implementar nuevo paciente, edición, eliminación y filtro de paciente.
- Crear la ficha completa del paciente.
- Guardar datos personales, mediciones y datos analíticos.

Recursos hardware/software:

- Java
- JavaFX
- FXML
- SQLite
- JDBC

Duración:

- 35 horas

---

## Fase 7: Consultas, mediciones y datos clínicos

Se implementará el registro de consultas nutricionales, mediciones, recomendaciones y datos clínicos, permitiendo consultar el historial del paciente.

Tareas:

- Registrar consultas nutricionales.
- Guardar mediciones y recomendaciones.
- Consultar el historial del paciente.

Recursos hardware/software:

- Java
- JavaFX
- SQLite

Duración:

- 26 horas

---

## Fase 8: Recetas y planes dietéticos

Se desarrollará la biblioteca de recetas reutilizables y la creación de planes dietéticos semanales vinculados a las consultas de cada paciente.

Tareas:

- Crear la biblioteca de recetas.
- Filtrar y gestionar recetas reutilizables.
- Asociar recetas a planes dietéticos por consulta.

Recursos hardware/software:

- Java
- JavaFX
- SQLite

Duración:

- 22 horas

---

## Fase 9: Agenda, alimentos y configuración

Se implementarán funcionalidades complementarias como la agenda semanal, la gestión de alimentos y suplementos, las preferencias visuales, la exportación e importación de datos y la eliminación de cuenta.

Tareas:

- Implementar agenda semanal.
- Gestionar alimentos y suplementos.
- Crear opciones de configuración, tema y copias locales.

Recursos hardware/software:

- Java
- JavaFX
- SQLite
- CSS
- Zip4j

Duración:

- 19 horas

---

## Fase 10: Generación de documentación del paciente

Se desarrollará la generación de documentación personalizada en PDF y documento editable ODT usando librerías externas, incluyendo datos del paciente, recomendaciones y plan dietético.

Tareas:

- Generar documentación PDF del paciente.
- Generar documento editable ODT.
- Reutilizar lógica común entre ambos formatos.

Recursos hardware/software:

- Java
- JavaFX
- SQLite
- Apache PDFBox
- Simple ODF / ODF Toolkit

Duración:

- 19 horas

---

## Fase 11: Sincronización y restauración con Supabase

Se integrará una sincronización opcional con Supabase para guardar y restaurar copias de seguridad en la nube, manteniendo SQLite como base de datos principal local.

Tareas:

- Configurar conexión con Supabase.
- Subir y restaurar copias de seguridad.
- Implementar sincronización automática configurable.

Recursos hardware/software:

- Java
- SQLite
- Supabase
- API REST

Duración:

- 17 horas

---

## Fase 12: Pruebas, corrección de errores y ajustes finales

Se realizarán pruebas sobre las funcionalidades principales de la aplicación, corrigiendo errores y ajustando el comportamiento de las pantallas, formularios, documentos generados y sincronización.

Tareas:

- Probar las funcionalidades principales.
- Corregir errores detectados durante las pruebas.
- Analizar calidad del código con SonarQube.

Recursos hardware/software:

- Visual Studio Code
- Java
- JavaFX
- SQLite
- Supabase
- SonarQube

Duración:

- 22 horas

---

## Fase 13: Documentación final y preparación de entrega

Se elaborará y revisará la documentación final del proyecto, incluyendo la actualización de diagramas, explicación de funcionalidades, planificación, diseño, pruebas y preparación de la entrega.

Tareas:

- Redactar la documentación final.
- Revisar capturas, diagramas y explicaciones técnicas.
- Preparar el proyecto para la entrega.

Recursos hardware/software:

- Visual Studio Code
- Draw.io
- GitLab

Duración:

- 18 horas

---

# Diagrama de Gantt

El diagrama de Gantt fue realizado utilizando Gantt Project.

![Diagrama de Gantt](../img/diagrama_gantt_nutriallin.png)

---

# Presupuesto

Para establecer los costes aproximados del proyecto se tendrán en cuenta los siguientes gastos:

- Trabajo de desarrollo y programación.
- Consumo eléctrico.
- Equipamiento informático.
- Herramientas y recursos utilizados durante el desarrollo.
- Conexión a internet.

---

# Presupuesto por partidas de inversión / gasto

| CONCEPTO | IMPORTE |
|--|--:|
| **A) INVERSIONES** | |
| Equipos informáticos | 1500 € |
| Mobiliario | 150 € |
| TOTAL INVERSIONES | 1650 € |
| **B) GASTOS** | |
| Personal | 3750 € |
| Gasto salarial 30% | 1125 € |
| Electricidad e internet | 150 € |
| Otros gastos generales | 100 € |
| TOTAL GASTOS | 5125 € |
| **TOTAL PRESUPUESTO** | **6775 €** |