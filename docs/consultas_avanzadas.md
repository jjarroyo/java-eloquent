# Consultas Avanzadas

A veces `find()` y `where()` no son suficientes y necesitamos aplicar un poco más de fuerza. ¡JavaEloquent tiene las herramientas para lograrlo muy fácilmente!

## Buscar varios al mismo tiempo: `whereIn()`
En lugar de hacer muchos `if` gigantes o buscar uno por uno repetidamente, puedes preguntarle a la BD: *"Tráeme a los usuarios que tengan o el ID 1, o el 2, o el 5"*.

```java
List<Integer> buscarEstos = List.of(1, 2, 5);

List<Usuario> miGrupo = new Usuario().query()
                               .whereIn("id", buscarEstos)
                               .get();
```

## Buscar por rango: `whereBetween()`
Si tienes un e-commerce y quieres buscar productos por un rango de precio (ej. entre $10 y $50).

```java
List<Producto> baratos = new Producto().query()
                                 .whereBetween("precio", 10, 50)
                                 .get();
```

## Buscar por parte de un texto: `whereLike()`
Si quieres crear una barra de búsqueda para que la persona escriba `"jor"` y le salga `"Jorge"`, `"Jordán"` o `"Mejorada"`. Usas `%` como comodín (que significa "cualquier texto aquí").

```java
// Buscar a todos los que su email termine en ".com"
List<Usuario> usuariosCom = new Usuario().query()
                                   .whereLike("email", "%.com")
                                   .get();

// O si buscamos alguien que tenga "jor" en alguna parte del nombre: "%jor%"
```

## OR: "Esto O lo otro"
Puedes combinar búsquedas. Por ejemplo: Que tenga más de 18 años **O** que sea administrador.

```java
List<Usuario> usuarios = new Usuario().query()
                                 .where("age", ">", 18)
                                 .orWhere("role", "admin")
                                 .get();
```

## Ordenar resultados: `orderBy()`, `latest()` y `oldest()`
No querrás que los artículos de tu blog salgan desordenados, ¿cierto?

```java
// Traer todo ordenado alfabéticamente de la A-Z
List<Producto> prod = new Producto().query().orderBy("name").get();

// Traer ordenado de la Z-A
List<Producto> prodAlReves = new Producto().query().orderByDesc("name").get();

// "latest()" trae los agregados más recientemente primero (ordenados por fecha).
List<Post> recientes = new Post().query().latest().get(); 
```

## Paginación: No explotes tu servidor
Si tienes 100,000 usuarios y haces `.all()`, tu computadora va a explotar. Para ello existe `paginate(página, cantidadXPagina)`.

```java
// "Pásame la página 2, y que cada página tenga 10 elementos"
Paginator<Usuario> usuariosPaginados = new Usuario().paginate(2, 10);

// Así le pasas al usuario los datos puros
List<Usuario> lista10Usuarios = usuariosPaginados.getData();

// Así le dices cuántas páginas hay en total
long totalDocumentos = usuariosPaginados.getTotal();
```

¡Ahora que ya sabes buscar como un Hacker profesional, vamos al nivel final! [Las Relaciones entre tablas](relaciones.md).
