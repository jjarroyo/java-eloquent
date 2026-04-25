# JavaEloquent - Introducción

¡Hola! Bienvenido a la documentación de **JavaEloquent**, un ORM para Java inspirado en el **Eloquent de Laravel**. Si alguna vez has usado Laravel (PHP), esto te va a parecer muy familiar. Si no lo has usado, ¡no te preocupes! Esta guía está hecha *"con plastilina"*, es decir, paso a pasito para que cualquier persona la entienda.

## ¿Qué es JavaEloquent?
Imagina que interactuar con tu base de datos (MySQL o SQLite) fuera tan fácil como hablar en español. 
Normalmente, en Java, para traer los datos de un usuario tienes que escribir cosas largas y horribles como:
```sql
SELECT * FROM usuarios WHERE id = 1;
// + 10 líneas de código Java para conectarte y leer la respuesta...
```

Con **JavaEloquent**, todo se resume a esto:
```java
Usuario miUsuario = new Usuario().find(1);
```
¡Boom! Ya tienes al usuario. Así de simple.

## ¿Para qué sirve?
JavaEloquent es un **ORM** (Mapeador Objeto-Relacional). En palabras simples:
Convierte las **Tablas de tu Base de Datos** en **Clases de Java**, y cada **Fila** de esa tabla en un **Objeto**.
* Tabla `usuarios` = Clase `Usuario`
* Fila 1 de la tabla = El objeto `miUsuario` que tiene nombre, edad, correo, etc.

## ¿Por dónde empiezo?
Te lo hemos dejado súper fácil en el menú lateral. Sigue este orden:
1. Pásate por **Configuración y BD** para decirle a tu proyecto dónde está tu Base de Datos.
2. Ve a **Creación de Modelos** para aprender a conectar tus tablas a Java.
3. ¡Empieza a jugar en la sección de **Consultas Básicas**!

---

> [!TIP]
> **Consejo Pro:** Si ves código en esta documentación que te sirve, ¡solo presiona el botón "Copiar" que aparece arriba a la derecha de los cuadros de código!
