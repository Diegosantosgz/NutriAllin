# DISEÑO

## Diseño del proyecto

En este apartado se describe la estructura y organización del proyecto NutriAllin a nivel de diseño. Se incluyen los principales diagramas utilizados durante la fase de planificación para representar la estructura de la aplicación, la base de datos y las funcionalidades principales del sistema.

---

## Diagrama de clases

Este diagrama representa la estructura de las clases principales de la aplicación y las relaciones existentes entre ellas.

![Diagrama de clases](../img/diagrama_clases_nutriallin.drawio.png)


---

## Diagrama de casos de uso

El siguiente diagrama muestra los actores implicados y las funcionalidades disponibles dentro de la aplicación.

Los actores principales son:

- Nutricionista
- Paciente

Entre las funcionalidades incluidas destacan:

- Iniciar sesión
- Registrar usuario
- Recuperar contraseña
- Gestionar pacientes
- Registrar consultas
- Gestionar agenda
- Gestionar alimentos
- Gestionar recetas
- Consultar historial y mediciones
- Configurar preferencias
- Cerrar sesión

![Diagrama de casos de uso](../img/diagrama_casos_uso_nutriallin.drawio.png)

---

## Diagrama de base de datos

Este diagrama representa la estructura de la base de datos SQLite utilizada por la aplicación. Muestra las tablas creadas, sus atributos y las relaciones existentes entre ellas.

Las entidades principales del sistema son:

- usuarios
- pacientes
- mediciones
- consultas
- alimentos
- consultas_programadas
- datos_analiticos
- paciente_alimentos
- recetas
- plan_dietetico
- copias_nutriallin (Supabase externo)

![Diagrama de base de datos](../img/diagrama_base_datos_nutriallin.drawio.png)

---

## Diseño de Interfaces

A continuación se muestran las principales pantallas de la aplicación NutriAllin. Las interfaces fueron diseñadas con JavaFX y SceneBuilder, utilizando archivos FXML para separar la parte visual de la lógica de la aplicación.

### Pantalla de Login

![Pantalla de login](../img/pantalla_login.png)

### Pantalla de Registro

![Pantalla de registro](../img/pantalla_registro.png)

### Pantalla de Recuperación de Contraseña

![Pantalla de recuperación de contraseña](../img/pantalla_recuperar_password.png)

### Pantalla Principal

![Pantalla principal](../img/pantalla_inicio.png)

### Pantalla de Pacientes

![Pantalla de pacientes](../img/pantalla_pacientes.png)

### Pantalla de ficha del paciente (1)

![Ficha del paciente](../img/pantalla_ficha_paciente_1.png)

### Pantalla de ficha del paciente (2)

![Ficha del paciente](../img/pantalla_ficha_paciente_2.png)

### Pantalla de Consulta (1)

![Pantalla de consulta](../img/pantalla_consulta_1.png)

### Pantalla de Consulta (2)

![Pantalla de consulta](../img/pantalla_consulta_2.png)

### Pantalla de Agenda

![Pantalla de agenda](../img/pantalla_agenda.png)

### Pantalla de Alimentos

![Pantalla de alimentos](../img/pantalla_alimentos.png)

### Pantalla de Recetas

![Pantalla de recetas](../img/pantalla_recetas.png)

### Pantalla de Configuración

![Pantalla de configuración](../img/pantalla_configuracion.png)

---

## Calidad

Para garantizar la calidad del proyecto se han seguido diferentes medidas durante el desarrollo:

- Uso de una arquitectura organizada basada en modelos, controladores y DAO.
- Utilización de SQLite como sistema de base de datos local estable y ligero.
- Uso de Git y GitLab para el control de versiones y recuperación ante posibles errores.
- Validación de los datos introducidos en los formularios.
- Almacenamiento seguro de contraseñas mediante hash.
- Realización de pruebas continuas tras implementar cada funcionalidad.
- Organización del código en paquetes para facilitar su mantenimiento.
- Diseño de interfaces claras e intuitivas orientadas a un entorno profesional.
- Análisis de calidad del código mediante SonarQube.

Además, la estructura de la aplicación se ha desarrollado de forma modular, permitiendo incorporar nuevas funcionalidades o mejoras futuras sin afectar al funcionamiento principal del sistema.

También, la aplicación incorpora una sincronización opcional con Supabase para guardar y restaurar copias de seguridad en la nube cuando exista conexión a internet. SQLite se mantiene como base principal, por lo que el funcionamiento local no depende de servicios externos.

Como posible mejora futura, la aplicación podrá incorporar un sistema de cambio de idiomas, como por ejemplo gallego, castellano o inglés.