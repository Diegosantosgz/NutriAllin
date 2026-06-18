# REQUIRIMIENTOS DEL SISTEMA

Este documento describe los requisitos del sistema NutriAllin, especificando la funcionalidad que ofrecerá y la forma en la que se llevará a cabo su desarrollo.

---

## Descripción General

NutriAllin es una aplicación de escritorio desarrollada en Java cuyo objetivo es facilitar la gestión de pacientes por parte de profesionales de la nutrición. La aplicación permitirá almacenar información relevante de los pacientes, registrar datos antropométricos y gestionar dietas personalizadas, todo ello en un entorno sencillo y accesible.

Se trata de un sistema diseñado para funcionar principalmente de manera local, sin necesidad de conexión constante a internet, priorizando la simplicidad, la rapidez y la organización de la información. Si la aplicación dispone de conexión a internet, también ofrece la opción de sincronizar una copia de seguridad en la nube mediante Supabase.

---

## Funcionalidades

Las principales funcionalidades del sistema serán las siguientes:

- Gestión de pacientes: registro, modificación y eliminación de pacientes en la base de datos.
- Registro de datos personales: almacenamiento de información del paciente.
- Registro de medidas antropométricas: peso, altura y otros datos relevantes.
- Gestión de consultas nutricionales con recomendaciones y medición asociada.
- Gestión de planes dietéticos semanales vinculados a consultas.
- Biblioteca de recetas reutilizables.
- Agenda semanal para organizar citas.
- Gestión de alimentos y suplementos.
- Consulta de historial: visualización de consultas, mediciones y planes dietéticos del paciente.
- Cálculo de valores nutricionales: cálculo automático de valores como el IMC, peso ideal y estimación de calorías recomendadas según el perfil del paciente.
- Sistema de copias de seguridad: exportación e importación manual mediante archivos ZIP protegidos con contraseña.
- Sincronización opcional en la nube mediante Supabase, usando autenticación por correo y contraseña para guardar y restaurar copias de seguridad asociadas a cada usuario. La sincronización puede ejecutarse manualmente o de forma automática cada 15 minutos si el usuario la mantiene activada.
- Generación de documentación personalizada en PDF y documento editable.
- Inicio de sesión del profesional: acceso restringido a la aplicación.



---

## Requerimientos no funcionales

- La aplicación deberá funcionar sin conexión a internet.
- El sistema deberá ser rápido y responder de forma inmediata a las acciones del usuario.
- El sistema deberá proporcionar cálculos fiables basados en fórmulas estándar del ámbito nutricional.
- El sistema deberá garantizar la persistencia de los datos mediante copias de seguridad manuales y sincronización opcional en la nube.
- La interfaz será sencilla, intuitiva y fácil de usar.
- Los datos se almacenarán en una base de datos local (SQLite).
- Se implementará un sistema básico de autenticación mediante login.
- La sincronización en la nube será opcional y la aplicación seguirá funcionando aunque no haya conexión a internet.
- Las copias en la nube deberán mantenerse separadas por cuenta de usuario mediante autenticación y políticas de seguridad en Supabase.

---

## Tipos de usuarios

El sistema contará con un solo tipo de usuario:

El nutricionista será el usuario principal del sistema, con acceso completo a todas las funcionalidades, incluyendo gestión de pacientes, dietas y datos asociados.

---

## Evaluación de la viabilidad técnica del proyecto

### Hardware requerido

El proyecto no requiere hardware específico, siendo suficiente un ordenador personal estándar para su desarrollo y ejecución.

### Software

Para el desarrollo del proyecto se utilizarán las siguientes herramientas:

- Java (lenguaje de programación)
- JavaFX (interfaz gráfica)
- SQLite (base de datos)
- JDBC (conexión a base de datos)
- Visual Studio Code (entorno de desarrollo)
- SceneBuilder (diseño de interfaces)
- Supabase (sincronización opcional de copias de seguridad)
- Apache PDFBox (generación de documentos PDF)
- Simple ODF / ODF Toolkit (generación de documentos editables ODT)
- Zip4j (generación e importación de copias ZIP protegidas con contraseña)

Estas tecnologías son adecuadas para el desarrollo de una aplicación de escritorio completa y no requieren infraestructura adicional.

---

## Interfaces externos

### Interfaces de usuario

- Pantalla de inicio de sesión
- Pantalla de registro y recuperación de contraseña
- Pantalla principal
- Pantalla de gestión de pacientes
- Pantalla de ficha del paciente
- Pantalla de consultas nutricionales
- Pantalla de agenda
- Pantalla de alimentos y suplementos
- Pantalla de recetas
- Pantalla de configuración

### Interfaces hardware

No se prevé la utilización de hardware externo.

### Interfaces software

- Conexión con base de datos SQLite mediante JDBC.
- Exportación e importación manual de la base de datos mediante archivos `.zip` protegidos con contraseña, permitiendo guardar copias en dispositivos externos o servicios como Google Drive con mayor seguridad.
- Integración opcional con Supabase mediante API REST y autenticación de usuario para copias de seguridad en la nube.

---

## Análisis de riesgos e interesados

### Riesgos identificados

- Falta de tiempo para completar todas las funcionalidades → se priorizarán las funcionalidades principales.
- Problemas técnicos con tecnologías desconocidas → se utilizarán herramientas conocidas.
- Posibles errores en el sistema → se realizarán pruebas continuas durante el desarrollo.

### Interesados

- Desarrollador del proyecto
- Profesionales de la nutrición (usuarios finales)

---

## Actividades

Las actividades principales del proyecto serán:

- Análisis de requisitos
- Diseño de la base de datos
- Diseño de la interfaz gráfica
- Desarrollo de la aplicación
- Pruebas y corrección de errores
- Documentación del proyecto

---

## Mejoras futuras

- Desarrollo de una versión web de la aplicación.
- Creación de una aplicación móvil para pacientes.
- Integración con servicios online.
- Recomendación de contenido externo (recetas, vídeos, etc.).
- Creación de dietas automáticas para pacientes diabéticos, hipertensos, etc (sin sal, sin azúcar...)