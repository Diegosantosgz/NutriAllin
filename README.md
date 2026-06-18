# Proyecto fin de ciclo


**¡Bienvenido a NutriAllin!** Una aplicación de escritorio para gestionar pacientes, consultas y seguimiento nutricional de forma sencilla y organizada.

<p align="center">
  <img src="doc/img/banner_nutriallin.png" width="100%">
</p>


## Descripción

NutriAllin es una aplicación de escritorio diseñada para facilitar la gestión diaria de una consulta nutricional, permitiendo centralizar la información de cada paciente, registrar sus consultas, controlar mediciones, planificar dietas semanales y mantener un seguimiento ordenado de su evolución.

La aplicación ayuda al profesional a trabajar con mayor rapidez, evitando tener la información repartida en documentos sueltos o herramientas externas. Desde una misma pantalla se pueden consultar los datos del paciente, revisar su historial, preparar nuevas consultas, asignar alimentos o suplementos y generar documentación personalizada.

NutriAllin también incorpora una biblioteca de recetas reutilizables, una agenda semanal para organizar citas y opciones de exportación en PDF y documento editable, lo que permite entregar al paciente recomendaciones y planes dietéticos de forma clara y profesional.

Aunque NutriAllin funciona de forma local, si el equipo dispone de conexión a internet también permite sincronizar una copia de seguridad en la nube mediante Supabase. La sincronización es opcional, puede realizarse manualmente desde la pantalla de configuración y también puede activarse de forma automática cada 15 minutos. Las copias se asocian al usuario autenticado mediante correo y contraseña.

El objetivo principal de NutriAllin es simplificar el trabajo del nutricionista, mejorar la organización de la consulta y ofrecer una experiencia más cómoda tanto para el profesional como para sus pacientes.

---

## Instalación / Puesta en marcha


Descarga NutriAllin en el siguiente enlace:

[Descargar NutriAllin](https://github.com/Diegosantosgz/NutriAllin/releases/latest)

Después, descomprime el archivo `.zip` y ejecuta `NutriAllin.exe`.

---

## Uso

NutriAllin se utiliza desde una interfaz gráfica sencilla, pensada para el trabajo diario de una consulta nutricional. El profesional inicia sesión con su cuenta y accede a un panel principal desde el que puede consultar próximas citas, revisar estadísticas básicas y entrar rápidamente en las secciones principales.

En el apartado de pacientes se pueden registrar nuevos pacientes, editar sus datos, consultar su ficha completa y revisar su historial de consultas, mediciones y planes dietéticos. En cada consulta es posible añadir recomendaciones, registrar mediciones y crear un plan dietético semanal.

La aplicación también permite gestionar una biblioteca de recetas reutilizables, organizar una agenda semanal de citas, controlar alimentos y suplementos, y generar documentación personalizada del paciente en formato PDF o documento editable.

Desde Configuración también se pueden exportar e importar copias locales protegidas en formato ZIP con contraseña, así como sincronizar o restaurar una copia de seguridad en la nube si existe conexión a internet.

NutriAllin centraliza la información de la consulta en un único entorno, facilitando el seguimiento del paciente y reduciendo el uso de documentos externos.

---

## Configuración de Supabase

NutriAllin funciona de forma local con SQLite, por lo que Supabase es opcional.

Para usar la sincronización en la nube, crea un proyecto en [Supabase](https://supabase.com/). Después, en el panel del proyecto, entra en **Project Settings > API** y copia la **Project URL** y la **anon public key**.

Por seguridad, el archivo real `config/supabase.properties` no se incluye en el repositorio. Para activarlo, crea ese archivo a partir de `config/supabase.example.properties` con este formato:

```properties
supabase.url=https://TU-PROYECTO.supabase.co
supabase.anonKey=TU_ANON_KEY
```

También es necesario crear en Supabase la tabla de copias usando el script incluido en:

`src/main/resources/sql/supabase_copias.sql`

Si no se configura este archivo, la aplicación seguirá funcionando localmente, pero no estarán disponibles la sincronización en la nube ni la recuperación mediante Supabase.

---

## Sobre el autor

Soy Diego Santos, estudiante de Desarrollo de Aplicaciones Multiplataforma en el IES Leliadoura, en Santa Uxía de Ribeira.

Durante mi formación he trabajado con tecnologías como Java, JavaFX, FXML, XML, HTML, CSS y SQLite, además de herramientas como Visual Studio Code.

Mis puntos fuertes son la constancia, la disciplina, la capacidad de aprendizaje y la atención al detalle.

Elegí desarrollar NutriAllin porque considero que la nutrición es un ámbito en el que una buena herramienta digital puede ayudar mucho a los profesionales que están empezando, que quieren mejorar su trabajo diario o que desean emprender con una consulta privada.

Contacto: diegosantosgonzalez7@gmail.com

---

## Licencia

Este proyecto está licenciado bajo los términos de la **MIT License**.

Se permite usar, copiar, modificar y distribuir el software, siempre que se mantenga el aviso de copyright y la licencia correspondiente.

El texto completo de la licencia se encuentra en el fichero [`LICENSE`](LICENSE)

---

## Índice

1. Anteproyecto
    * 1.1. [Idea](doc/templates/1_idea.md)
    * 1.2. [Necesidades](doc/templates/2_necesidades.md)
2. [Análisis](doc/templates/3_analise.md)
3. [Planificación](doc/templates/4_planificacion.md)
4. [Diseño](doc/templates/5_deseño.md)
5. Implantación
    * 5.1 [Implementación](doc/templates/6_implementacion.md)
    * 5.2 [Producción](doc/templates/7_producion.md)


## Guía de contribución

Las contribuciones podrían ser corregir errores, mejorar la interfaz, optimizar el código o añadir nuevas funcionalidades.

Para mantener la organización del proyecto, se recomienda respetar la estructura actual por paquetes: `modelo`, `dao`, `controlador`, `util` y `resources`.

El proyecto no utiliza Maven, por lo que las librerías externas deben mantenerse en `src/lib`.

Antes de proponer cambios importantes, se recomienda probar la aplicación y comprobar que no se rompe la gestión de pacientes, consultas, copias de seguridad ni generación de documentos.

---

## Links

- [Documentación de Java](https://docs.oracle.com/en/java/)
- [Documentación de JavaFX](https://openjfx.io/)
- [Documentación de SQLite](https://www.sqlite.org/docs.html)
- [Documentación de Supabase](https://supabase.com/docs)
- [Documentación de Apache PDFBox](https://pdfbox.apache.org/)
- [Documentación de Simple ODF / ODF Toolkit](https://odftoolkit.org/simple/index.html)
- [Documentación de Zip4j](https://github.com/srikanth-lingala/zip4j)
- [Documentación de SonarQube](https://docs.sonarsource.com/?_gl=1*1fzbp9*_up*MQ..*_gs*MQ..&gclid=Cj0KCQjwz9_QBhD_ARIsADnSCfAJJ8dp9nBdeaBKodvogoUJfiW0wXuAsj0QT4-rzYe0ZMoBvrFY1zYaAhdVEALw_wcB&gbraid=0AAAAAC0fKmq2qmPt47uPiKaRgtnJG9r_G)
- [Documentación de Jpackage](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jpackage.html)
