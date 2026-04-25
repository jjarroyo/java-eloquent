# Consultas Básicas (Queries)

Buscar cosas en tu base de datos suele ser un dolor de cabeza, ¡pero no con JavaEloquent! Vamos a ver cómo encontrar a los usuarios que guardamos en las lecciones anteriores de la forma más fácil posible.

## `find(id)`: Encontrar a alguien por su ID
Esta es la acción que más usarás. Sirve para traer una sola fila de información si conoces su "código" o número de ID.

```java
// Búscame al usuario que es el número 5 en la tabla
Usuario pedro = new Usuario().find(5);

System.out.println("Encontré a " + pedro.name);
```
*Si el usuario número 5 no existe, `pedro` será `null` (vacío).*

## `findOrFail(id)`: Encontrar o Morir
Igual que el de arriba, pero si no encuentra al usuario número 5, en vez de devolver `null`, **arrojará un Error (Excepción)** automáticamente. Muy útil para mostrar páginas de "Error 404 No Encontrado".

```java
Usuario ana = new Usuario().findOrFail(5);
```

## `all()`: Traer a absolutamente todos
Si quieres ver todo el directorio telefónico o todos los productos.

```java
// Te devuelve una Lista de usuarios
List<Usuario> todos = new Usuario().all();

// Cuentas cuántos hay
System.out.println("Tenemos " + todos.size() + " usuarios en total.");
```

## `first()` y `last()`: El primero y el último
A veces solo quieres agarrar el primer elemento que esté en tu tabla, o el último que se registró.

```java
Usuario elMasViejo = new Usuario().first();
Usuario recienLlegado = new Usuario().last();
```

## `where(columna, valor)`: El Buscador Mágico
¿Qué pasa si quieres buscar por email o por edad en lugar del ID? Para eso existe `where()`.

```java
// "Tráeme al que tenga este email, y de la lista dame el primero en saltar"
Usuario buscado = new Usuario().query()
                        .where("email", "pedro@email.com")
                        .first();
```

También puedes usar signos lógicos: **Mayor que `>`, Menor que `<`, etc**.

```java
// Tráeme a TODOS los que tengan más de 18 años
List<Usuario> mayores = new Usuario().query()
                               .where("age", ">", 18)
                               .get(); // get() significa "ejecuta y dame la lista"
```

## Contar cuántos hay: `count()`
```java
long cantidadDeAnas = new Usuario().query()
                             .where("name", "Ana")
                             .count();
```

¿Súper fácil, no? ¡Estás listo para cosas más pro en nuestras [Consultas Avanzadas](consultas_avanzadas.md)!
