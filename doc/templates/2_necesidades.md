# Estudio de necesidades y modelo de negocio
---

## Justificación de las necesidades detectadas que cubre el sistema



Actualmente los nutricionistas y dietistas que trabajan de forma autónoma o en pequeñas consultas, no disponen de una herramienta sencilla, gratuita y específica para gestionar la información de sus pacientes. En la mayoría de los casos suelen utilizar hojas de cálculo, documentos en papel o aplicaciones diferentes, lo que dificulta la organización de los datos y el seguimiento de cada paciente.
Además, la mayoría de las aplicaciones de nutrición están orientadas al paciente y no a los profesionales.

Es necesario desarrollar un proyecto como NutriAllin porque facilitaría el trabajo de los profesionales de la nutrición, reuniendo toda la información del paciente en una sola aplicación, de esta forma, el nutricionista podrá ahorrar tiempo, organizar mejor los datos, consultar rápidamente la información de cada paciente y realizar un seguimiento más completo de su evolución.
Esta necesidad puede resolverse mediante una aplicación de escritorio local que disponga de un sistema de inicio de sesión y permita almacenar toda la información de los pacientes en una base de datos.
Aunque el funcionamiento principal será local, también se tiene en cuenta la necesidad de proteger los datos ante posibles pérdidas. Por ello, si existe conexión a internet, la aplicación permite sincronizar una copia de seguridad en la nube mediante Supabase, manteniendo separadas las copias de cada cuenta de usuario.
Se puede desarrollar una herramienta sencilla, diseñada específicamente para las necesidades de los nutricionistas, como alternativa a otras aplicaciones demasiado complejas o de pago.

Como desarrolladores, podemos contribuir creando una aplicación adaptada a las necesidades reales de los profesionales, centrándonos en la simplicidad, la utilidad y la facilidad de uso.


Para desarrollar NutriAllin se utilizarán los siguientes medios y recursos:

- Un ordenador personal.
- Java para la lógica de la aplicación.
- JavaFX para la interfaz gráfica.
- SQLite como base de datos local.
- JDBC para la conexión con la base de datos.
- Git y GitLab para el control de versiones.
- Draw.io para la elaboración de diagramas UML.
- Supabase para la sincronización opcional de copias de seguridad en la nube y la autenticación remota mediante correo electrónico.
- SonarQube para la revisión de calidad de código, vulnerabilidades y mantenibilidad.

<hr style="width:50%;margin-left:0">

Las necesidades a realizar son las siguientes:

- Análisis de las necesidades.
- Diseño de la base de datos.
- Elaboración de diagramas UML.
- Diseño de la interfaz.
- Desarrollo del inicio de sesión.
- Programación del CRUD de pacientes.
- Registro de medidas antropométricas, antecedentes e historia dietética.
- Desarrollo del sistema de dietas.
- Realización de pruebas.
- Corrección de errores.
- Elaboración de la documentación final.

---


Se empleará una metodología incremental. El proyecto se desarrollará por fases, implementando primero las funcionalidades básicas y añadiendo progresivamente nuevas características.
El proyecto será realizado por una única persona. No obstante, se cuenta con la opinión de un nutricionista para comprobar que la aplicación responde a necesidades reales.
Se contará con el tiempo correspondiente al periodo de desarrollo del proyecto de FCT, además del tiempo dedicado fuera del horario lectivo.
Se estima que serán necesarias entre 8 y 10 semanas para completar el proyecto.

---

# Posibilidades de comercialización

NutriAllin no tiene ánimo de lucro, por lo cual existe la posibilidad de distribuirla gratuitamente entre profesionales autónomos, pequeñas consultas o estudiantes de nutrición.
En un futuro, si se llegase a comercializar con un volumen masivo de usuarios, existiría la posibilidad de implementar un pago mensual para mantener la infraestructura, también se podría desarrollar una versión móvil o una versión conectada a Internet.

---

## 1. Viabilidad

### 1.1 Viabilidad técnica

El proyecto puede realizarse con un único desarrollador y los recursos necesarios son fácilmente accesibles: un ordenador personal y herramientas de software gratuitas. Además, no existe ningún impedimento técnico importante. La aplicación funcionará de forma local, por lo que no dependerá de una conexión constante a internet. Además, si el equipo dispone de conexión, podrá utilizar una sincronización opcional con Supabase para guardar y restaurar copias de seguridad en la nube.

---

### 1.2 Viabilidad económica

El proyecto no tiene como objetivo obtener beneficios económicos, al tratarse de un desarrollo académico. Sin embargo, esto no significa que no existan costes asociados.

Para su desarrollo se han tenido en cuenta gastos como el trabajo de programación, el equipamiento informático, la electricidad, la conexión a internet y otros recursos necesarios. Aunque las herramientas utilizadas no requieren licencias de pago, el proyecto cuenta con un presupuesto estimado en la fase de planificación.

---

## Competencia



Existen aplicaciones como MyFitnessPal o Yazio, aunque están orientadas al usuario final y no a la gestión profesional de pacientes.
También existen programas profesionales como Nutrium para consultas de nutrición, pero suelen ser costosas y están dirigidos a clínicas o empresas con mayor capacidad económica.


Los principales productos sustitutivos son:

- Hojas de cálculo.
- Documentos de texto.
- Fichas en papel.
- Programas de pago para nutricionistas.

---

# Ideas para su comercialización



## Promoción

Las técnicas elegidas de marketing para promocionar la aplicación son:

- Publicación del proyecto en GitHub o GitLab.
- Difusión en redes sociales.
- Creación de una pequeña página web informativa.
- Presentación del proyecto en el centro educativo o en eventos relacionados con la nutrición.

Estas técnicas son gratuitas, fáciles de utilizar y permiten llegar directamente al público al que está dirigida la aplicación.

---

## Modelo de negocio

El modelo elegido para NutriAllin será un modelo de libre distribución al tratarse de un proyecto académico. La aplicación podrá descargarse, instalarse y utilizarse sin coste económico.
Se ha escogido este modelo porque el objetivo principal de NutriAllin es ofrecer una herramienta accesible para profesionales que no pueden asumir el coste de otras aplicaciones existentes.

Además, al tratarse de un proyecto académico, no se pretende obtener un beneficio económico, sino desarrollar una aplicación útil y funcional que pueda ayudar a los nutricionistas en su trabajo diario.

En caso de que la aplicación llegase a comercializarse, podría establecerse una pequeña cuota mensual destinada únicamente a cubrir los costes de mantenimiento, infraestructura cloud y servicios externos necesarios para su funcionamiento.