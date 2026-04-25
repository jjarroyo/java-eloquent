# Creación de Modelos

¡Aquí está el corazón de JavaEloquent! Un "Modelo" es simplemente una clase en Java que representa una tabla en tu Base de Datos.

## Tu Primer Modelo
Imagina que tienes una tabla llamada `usuarios` en la base de datos con columnas como `id`, `name`, y `email`. Tu modelo se vería exactamente así:

```java
import com.eloquent.model.EloquentModel;
import com.eloquent.annotations.Table;
import com.eloquent.annotations.PrimaryKey;

// Le decimos cómo se llama la tabla en la BD
@Table("usuarios")
public class Usuario extends EloquentModel<Usuario> {

    // Si tu llave primaria no se llama "id", se lo puedes indicar así:
    @PrimaryKey("id")
    public int id;
    
    // Y aquí pones las columnas de tu tabla
    public String name;
    public String email;
    public int age;
}
```

### Explicando con plastilina:
- **`extends EloquentModel<Usuario>`:** Esta frase es obligatoria. Le da superpoderes mágicos a tu clase (la capacidad de guardarse, buscar, borrar).
- **`@Table("usuarios")`:** Si tienes una tabla con un nombre raro, aquí le dices cómo buscarla. Si no pones esto, él asume de forma inteligente que tu clase `Usuario` busca una tabla `usuarios`.
- **Las variables (`public String name;`):** Deben llamarse **igualito** a como se llaman las columnas en tu base de datos. ¡No hay que usar Getters ni Setters tediosos!

## Ocultar Campos
A veces quieres traer un usuario de la BD pero **no** quieres que su contraseña se muestre si lo conviertes en texto o lo mandas a internet. Para eso usas `@Hidden`:

```java
import com.eloquent.annotations.Hidden;

public class Usuario extends EloquentModel<Usuario> {
    public String email;
    
    @Hidden
    public String password; // JavaEloquent lo esconde
}
```

¡Listo! Ya tienes creado el puente entre Java y tu Tabla. ¿Qué podemos hacer ahora? Ve a la sección [Insertar, Actualizar y Borrar](insertar_actualizar.md) para descubrirlo.
