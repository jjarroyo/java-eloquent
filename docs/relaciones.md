# Relaciones entre tablas

En una base de datos real, las cosas no existen por sí solas. Los *Usuarios* tienen *Comentarios*, y los *Artículos* tienen un *Autor*.
Conectar estas tablas a pura lógica usando código SQL es aburridísimo. En JavaEloquent se hace con métodos amigables que explican qué es uno del otro.

## 1. HasOne: "Tiene Uno solo"
Un "Usuario" solo puede tener un "Perfil" (biografía en la red social). Así se conectan:

Imagínate la clase `Usuario`, le metes un método diciendo que él "Tiene Un (Has One)" Perfil:
```java
// En tu archivo Usuario.java
public class Usuario extends EloquentModel<Usuario> {
    public String name;

    // Aquí le enseñamos a JavaEloquent sobre la conexión:
    public Perfil profile() {
        // hasOne(ClaseConLaQueSeRelaciona.class)
        return hasOne(Perfil.class);
    }
}
```
**¿Cómo se usa?**
```java
Usuario jorge = new Usuario().find(1);
Perfil elPerfilDeJorge = jorge.profile(); // ¡Pum! magia.

System.out.println("Su biografía es: " + elPerfilDeJorge.bio);
```
*(Para que funcione, tu tabla `perfiles` en la Base de Datos debe tener una columna llamada `usuario_id`).*

## 2. HasMany: "Tiene Muchos"
Un "Usuario" puede tener muchos "Post" (Artículos de un blog) escritos por él.

```java
// En tu archivo Usuario.java
public class Usuario extends EloquentModel<Usuario> {

    // Él tiene muuuchos artículos:
    public List<Post> posts() {
        return hasMany(Post.class);
    }
}
```
**¿Cómo se usa?**
```java
Usuario ana = new Usuario().find(2);

// Nos devuelve una Lista con todos los artículos que Ana ha escrito
List<Post> articulosDeAna = ana.posts();

for(Post p : articulosDeAna) {
    System.out.println("Ana escribió: " + p.title);
}
```
*(Nuevamente, tu tabla `posts` debe de tener un `usuario_id`).*

## 3. BelongsTo: "Pertenece A..."
Este es al revés que los anteriores. Si estás viendo un **Artículo**, ¿cómo sabes quién es su **Usuario (Dueño)**? Él "pertenece a (Belongs To)" un Usuario.

```java
// En tu archivo Post.java
public class Post extends EloquentModel<Post> {
    public String title;
    public int usuario_id; // Columna en BD que dice quién es el dueño

    // Este Post pertenece a un usuario específico
    public Usuario autor() {
        return belongsTo(Usuario.class);
    }
}
```
**¿Cómo se usa?**
```java
Post elUltimoPost = new Post().last();
Usuario elQueLoEscribio = elUltimoPost.autor();

System.out.println("Este artículo fue escrito por: " + elQueLoEscribio.name);
```

### ¿Ves lo sencillo que es?
JavaEloquent hace casi todo el trabajo sucio por ti, buscando automáticamente la palabra `_id` para conectar las tablas. Así evitas crear largos `JOINS` y `SELECTS` para saber de quién es cada cosa.

## 4. Filtrar por Relaciones (has, whereHas)
A veces no necesitas obtener los datos de la relación, sino **filtrar tus resultados** basándote en si existe o no dicha relación.

### `has` y `doesntHave`
Te permiten traer registros que tengan (o no tengan) al menos un registro relacionado.

```java
// Obtener todos los Usuarios que SÍ hayan escrito al menos un Post
List<Usuario> escritores = Usuario.query()
    .has("posts", "usuario_id")
    .get();

// Obtener Usuarios que NO tengan posts (fantasmas)
List<Usuario> fantasmas = Usuario.query()
    .doesntHave("posts", "usuario_id")
    .get();
```

### `whereHas` y `whereDoesntHave`
Te permiten ser más específico. Sirven para traer registros que tengan una relación **que cumpla con ciertas condiciones**.

```java
// Obtener Usuarios que tengan al menos un Post que esté "publicado"
List<Usuario> autoresPublicados = Usuario.query()
    .whereHas("posts", "usuario_id", query -> query.where("published", true))
    .get();
```

---

¡Felicidades! Has terminado la documentación express de JavaEloquent. ¡A programar!
