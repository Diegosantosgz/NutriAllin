# Fase de implementación

## Estructura: Modelo-Vista-Controlador con DAOs

![Estructura del proyecto](../img/estructura_proyecto.png)

La aplicación usa una estructura modelo-vista-controlador usando DAOs para acceder a los datos.

El modelo: contiene las clases que representan los datos principales.

La vista: contiene las pantallas de la aplicación, creadas con SceneBuilder.

El controlador: contiene la lógica de cada pantalla FXML.

El DAO: contiene el acceso a la base de datos SQLite.

---

## Configuración de JavaFX con JSON

Para la configuración de JavaFX se usan 2 JSON: `launch.json` y `settings.json`. Estos archivos sirven para configurar el entorno local del desarrollo en Visual Studio Code.

### launch.json

![Configuracion launch.json](../img/configuracion_launch.json.png)

Define como se ejecuta el proyecto desde Visual Studio Code

### settings.json

![Configuracion settings.json](../img/configuracion_settings.json.png)

Aquí especifica :

- La carpeta donde esta el código (en src)
- La carpeta donde estan los recursos utilizados (En src/main/resources)
- la carpeta de compilacion sin el ejecutable (bin) tambien ignorada por el gitignore
- las librerias externas de JavaFX que utiliza para la aplicación(.jar).

---

## Gestión de usuarios y seguridad

<img src="../img/recuperar_password.png" alt="Recuperar contraseña" width="300"> 

La aplicación permite registrar usuarios, iniciar sesión y recuperar la contraseña en caso de olvido

Para mejorar la seguridad, las contraseñas no se guardan directamente en la base de datos. Antes de almacenarse, se procesan mediante la clase `PasswordHasher`, que genera un hash de la contraseña.

De esta forma, aunque la base de datos almacene la contraseña del usuario, no guarda el texto original.

También se comprueba que la contraseña cumpla unos requisitos mínimos:

- Tener al menos 6 caracteres.
- Contener al menos una letra mayúscula.
- Contener al menos un carácter especial.

## Recuperación de contraseña

La recuperación de contraseña se realiza utilizando Supabase Auth.

Cuando el usuario solicita recuperar su contraseña, la aplicación envía una petición a Supabase para que mande un correo electrónico con un enlace de recuperación.

La aplicación utiliza una URL local de redirección:

`http://localhost:53124/recuperar-password`

Al abrir el enlace Supabase envia un token de recuperación, con ese token se puede guardar la nueva contraseña y el `PasswordHasher` hashea la contraseña para SQLite.

---

## Sincronización con Supabase

![Sincronizacion Supabase](../img/sincronizacion_supabase.png)


Para poder conectar la aplicación con Supabase se necesita una URL del proyecto y una API Key.

Estos datos no están escritos directamente en el código fuente, ya que no es seguro dejar claves privadas o datos de configuración sensibles dentro del repositorio.

Por este motivo, se creó un archivo de configuración local ignorado al repositorio con .gitignore:


`config/supabase.properties`

![config_supabase_properties](../img/config_supabase_properties.png)

---

## Dato a tener en cuenta de la sincronización con Supabase

Como la contraseña está hasheada y he usado el Supabase Auth para validar correo y contraseña, aquí se presenta un problema resuelto de la siguiente manera:

El problema es que al estar la contraseña hasheada en SQLite, Supabase no puede utilizar ese hash para iniciar sesión en su propio sistema de autenticación.

pues bien, esto se resolvió guardando la contraseña en sesión activa, al momento de cerrar sesión o cerrar la aplicación, se elimina. Con esto el autenticador de supabase valida correctamente enviando un token de sesion, y así permitiendo la subida o la restauracion de las copias de seguridad. 

---

## Acceso a datos mediante DAO

La aplicación utiliza SQLite como base de datos principal. Para acceder a la información se usan clases DAO, que se encargan de realizar las operaciones SQL.

Así los controladores no trabajan directamente con la base de datos, sino que llaman a métodos de los DAO.

Algunos ejemplos son:

- `UsuarioDAO`: gestiona el registro, inicio de sesión y actualización de contraseñas.
- `PacienteDAO`: gestiona los datos de los pacientes.
- `ConsultaDAO`: guarda y consulta las consultas nutricionales.
- `MedicionDAO`: gestiona las mediciones corporales.
- `RecetaDAO`: gestiona la biblioteca de recetas.
- `PlanDieteticoDAO`: relaciona recetas con consultas y pacientes.

Para comprobar los datos realizados por los DAO se guardaban correctamente he utilizado: "DB Browser for SQLite"

He aquí un ejemplo de la tabla usuarios:

![DB Browser for SQLite](../img/db_browser_sqlite.png)

---

## Librerías externas

![Librerías externas](../img/librerias_externas.png)

Para el proyecto he utilizado varias librerías externas_

- PDFBox se utiliza para generar documentos PDF del paciente.

- Simple ODF se utiliza para generar documentos ODT editables.

- SQLite JDBC permite que Java pueda conectarse con la base de datos SQLite.

- Zip4j se utiliza para exportar la base de datos `.db` dentro de un archivo `.zip` protegido con contraseña.

---

## Generación de documentación del paciente

Para generar la documentación del paciente se creó varias clases separadas.

La clase `DocumentacionPacientePdf` se encarga de generar el documento en formato PDF utilizando PDFBox.

La clase `DocumentacionPacienteEditable` se encarga de generar el documento editable en formato ODT utilizando Simple ODF.

Además, se creó la clase `DocumentacionPacienteComun`, que contiene métodos y datos compartidos por ambos formatos. Así se evita repetir lógica entre el PDF y el ODT.

Esta separación permite mantener el código más organizado, ya que cada clase tiene una responsabilidad concreta:

- `DocumentacionPacientePdf`: genera el PDF.
- `DocumentacionPacienteEditable`: genera el ODT editable.
- `DocumentacionPacienteComun`: contiene lógica común para ambos documentos.

A continuación muestro un ejemplo de cómo quedaría un PDF: [parte 1](../img/ejemplopdf_parte1.png) / [parte 2](../img/ejemplopdf_parte2.png).

---

## Estilos visuales: CSS global y estilos inline

La aplicación utiliza una hoja de estilos CSS global llamada `preferencias.css`.

Este archivo se usa para aplicar preferencias visuales generales, como el tema claro, el tema oscuro y el tamaño de la fuente.

Desde la pantalla de configuración, el usuario puede cambiar estas preferencias visuales. Además del CSS global, algunos elementos de los archivos FXML tienen estilos inline. Estos estilos se aplican directamente sobre botones, paneles, etiquetas o contenedores concretos.

Los estilos inline se utilizaron para ajustar detalles específicos de cada pantalla, como colores, bordes, espaciados, fondos o tamaños.

De esta forma, el CSS global se encarga de los cambios generales de tema y fuente, mientras que los estilos inline permiten personalizar elementos concretos de la interfaz.

A continuación, un ejemplo de como e aplicado estilos inline con SceneBuilder:

<img src="../img/estilo_inline_scenebuilder.png" width="450">

---


## SonarQube

Para revisar la calidad, las vulnerabilidades y los duplicados del código se utilizó SonarQube.

Levanté un servidor local con Docker, poniendo el puerto 9000 para abrirlo desde el navegador.

<img src="../img/docker_localhost_9000.png" width="450">

Una vez que ya levanté el servidor, se creó un proyecto local llamado `NutriAllin` y ejecutó el analisis con el SonnarScanner.

<img src="../img/sonarqube_analizado.png" width="450">

Basicamente revisa patrones de seguridad,mantenibilidad y duplicados, para informarte de ello.

Aquí pongo un ejemplo de como me manda avisos sobre el codigo, detectó un `System.out.println`y recomendó sustituirlo por un sistema logging.

<img src="../img/sonarqube_mejora_calidad.png" width="450">

No lo modifica automaticamente, sirve como herramienta de apoyo  para evitar errores, malas prácticas y mejoras de mantenibilidad.

Después de corregir varios problemas (issues) como podemos observar en el apartado `Maintainability`, el segundo analisis, ha bajado de 145 a 76.

<img src="../img/sonarqube_segundo_analisis.png" width="450">

---

## Webgrafía

- [Documentacion de SonarQube Servidor](https://medium.com/@denis.verkhovsky/sonarqube-with-docker-compose-complete-tutorial-2aaa8d0771d4)

- [Documentacion de SonarQube Cliente](https://medium.com/@index23/start-sonarqube-server-and-run-analyses-locally-with-docker-4550eb7112a3)