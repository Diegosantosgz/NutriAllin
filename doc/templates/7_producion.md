# Fase de producción

# Manual técnico y de administración

### Información relativa a la instalación o despliegue:

NutriAllin se distribuye como una aplicación de escritorio para Windows mediante un archivo comprimido `.zip`.

Para facilitar la puesta en marcha, se generó un ejecutable con `jpackage`. Este empaquetado incluye el archivo `NutriAllin.exe`, las librerías externas necesarias y un runtime de Java, por lo que el usuario no necesita instalar Java manualmente.

El proceso de instalación consiste en:

- Descargar el archivo `NutriAllin.zip`.
- Descomprimir el archivo en una carpeta del equipo.
- Ejecutar `NutriAllin.exe`.

La aplicación funciona principalmente de forma local, utilizando SQLite como base de datos. La sincronización con Supabase es opcional y solo requiere conexión a internet si se quiere subir o restaurar una copia de seguridad en la nube.

Al ejecutar la aplicación por primera vez, Windows puede mostrar un aviso de SmartScreen porque el ejecutable no está firmado digitalmente. En ese caso, se debe pulsar en `Más información` y después en `Ejecutar de todas formas`.

![Microsoft Defender](../img/Microsoft_Defender.png)

---

### Información relativa a la administración del sistema, es decir, tareas que se deberán realizar una vez que el sistema esté funcionando, como por ejemplo

La administración principal de la aplicación se realiza desde la pantalla de configuración.

Las tareas más importantes son:

- Exportar copias de seguridad locales en formato `.zip` protegidas con contraseña.
- Importar copias de seguridad previamente generadas.
- Activar o desactivar la sincronización automática con Supabase.
- Restaurar una copia de seguridad guardada en la nube.
- Gestionar la cuenta del usuario y la eliminación de sus datos.

SQLite se mantiene como base de datos principal de la aplicación. Supabase se utiliza únicamente como apoyo para autenticación, recuperación de contraseña y copias de seguridad opcionales.

Además, durante la recuperación de contraseña se utiliza Supabase Auth. La aplicación envía un correo electrónico al usuario con un enlace de recuperación, de forma que el cambio de contraseña se realiza a través del correo asociado a la cuenta.

---

### Información relativa al mantenimiento del sistema

El mantenimiento de la aplicación consiste en revisar errores detectados durante el uso, mejorar validaciones, optimizar el código y actualizar la documentación cuando se incorporen nuevas funcionalidades.

Para revisar la calidad del código se utilizó SonarQube, que permite detectar problemas de mantenibilidad, seguridad y duplicación.

Las incidencias podrán comunicarse al desarrollador del proyecto para su revisión. En caso de futuras versiones, los cambios podrían organizarse mediante control de versiones en Git.

---

# Manual de usuario

### Formación de usuarios 

La aplicación está pensada para ser sencilla e intuitiva, por lo que no sería necesaria una formación compleja.

Aun así, se recomienda una breve explicación inicial para conocer las pantallas principales: inicio de sesión, pacientes, ficha del paciente, consultas, agenda, alimentos, recetas y configuración.

### Instrucciones iniciales

Para comenzar a utilizar NutriAllin, el usuario debe abrir `NutriAllin.exe`.

A continuación debe registrarse o iniciar sesión con una cuenta existente. Una vez dentro de la aplicación, podrá acceder al panel principal y comenzar a gestionar sus pacientes.

El uso básico de la aplicación sería:

- Crear o iniciar sesión con un usuario.
- Registrar pacientes.
- Acceder a la ficha de un paciente.
- Crear consultas nutricionales.
- Añadir mediciones, recomendaciones y planes dietéticos.
- Gestionar citas desde la agenda.
- Exportar documentación del paciente en PDF o documento editable.
- Realizar copias de seguridad desde configuración.

---

### FAQ

**Es necesario instalar Java para usar NutriAllin?**

No. La versión empaquetada incluye el runtime necesario para ejecutar la aplicación.

**La aplicación necesita internet para funcionar?**

No. La aplicación funciona localmente con SQLite. Solo se necesita internet para la recuperación de contraseña y la sincronización opcional con Supabase.

**Es gratis?**

Como proyecto académico si. Si se llegase a comercializar, se plantearía implementar un módico precio mensual para el mantenimiento de la base de datos en la nube.

**Se pueden hacer copias de seguridad?**

Sí. Desde configuración se pueden exportar copias locales protegidas con contraseña y también sincronizar una copia en la nube mediante Supabase.

**Cómo se recupera una contraseña olvidada?**

La recuperación de contraseña se realiza mediante Supabase Auth. El usuario introduce su correo electrónico y recibe un enlace de recuperación para establecer una nueva contraseña.

---

# Protección de datos de carácter personal

NutriAllin almacena datos personales e información relacionada con la salud de los pacientes, por lo que es necesario tratarlos con especial cuidado. La aplicación almacena los datos en una base de datos SQLite local. El acceso está protegido mediante inicio de sesión y las contraseñas no se guardan en texto plano, sino mediante hash.

El correo electrónico del usuario se utiliza para el registro, la recuperación de contraseña y la autenticación remota con Supabase. En el caso de la recuperación, Supabase Auth envía un enlace al correo asociado a la cuenta para permitir el cambio de contraseña.

Las copias de seguridad locales se exportan en formato `.zip` protegido con contraseña. Además, la sincronización con Supabase es opcional y las copias quedan asociadas a la cuenta autenticada del usuario.

Se recomienda que el usuario guarde las copias de seguridad en un lugar seguro y no comparta archivos que puedan contener datos personales de los pacientes.