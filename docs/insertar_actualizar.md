# Insertar, Actualizar y Borrar

JavaEloquent fue hecho para que no tengas que escribir molestos `INSERT INTO` o `UPDATE`. Literalmente trabajas interactuando con variables en Java.

## Guardar en Base de Datos (Insertar)
Para guardar un usuario nuevo, simplemente creas uno con `new`, le pones datos y gritas `.save()`.

```java
// 1. Instanciamos un usuario en blanco
Usuario nuevo = new Usuario();

// 2. Le llenamos los datos
nuevo.name = "Jorge Pérez";
nuevo.email = "jorge@email.com";
nuevo.age = 25;

// 3. ¡Lo enviamos a la Base de Datos!
nuevo.save();
```
*Tip: Al hacer `save()`, JavaEloquent es inteligente y si la base de datos le genera un ID (Auto Increment), ¡se lo pondrá a tu variable `nuevo` automáticamente!*

También puedes crearlo e insertarlo en una sola línea usando `Map.of`:
```java
// Crea y guarda en la base de datos inmediatamente
new Usuario().create(Map.of(
    "name", "Ana María",
    "email", "ana@email.com"
));
```

## Actualizar Datos
Si el usuario ya existe y quieres cambiarle un dato (como la edad), lo llamas de la base de datos, cambias la variable y vuelves a decirle `.save()`.

```java
// Buscamos al usuario de ID = 1
Usuario jorge = new Usuario().find(1);

// Cumplió años
jorge.age = 26;

// Se actualiza en la base de datos mágicamente
jorge.save();
```

## Borrar a alguien
De la misma forma intuitiva, si quieres deshacerte de un registro de tu BD, simplemente llámalo o crealo con el ID exacto, y dale `delete()`.

```java
// Traemos al usuario 2
Usuario felipe = new Usuario().find(2);

// Lo borramos de la base de datos
felipe.delete();

System.out.println("Adiós Felipe");
```

¡Así de fácil manejas los datos! Y te aseguro que todo es seguro y sin peligro de "SQL Injection".

Ahora veamos cómo encontrar a las personas que queremos en [Consultas Básicas](consultas_basicas.md).
