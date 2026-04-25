# Configuración y Conexión

Antes de poder hacer magia, necesitamos decirle a JavaEloquent dónde está tu Base de Datos. No te asustes, ¡es solo una línea de código!

## Paso 1: Configurar la Conexión

Al principio de tu programa (generalmente en tu método `main`), debes llamar a `DB.configure(...)`. 

### Si usas MySQL
Se hace así, pasándole el Servidor, Puerto, Base de Datos, Usuario y Contraseña:

```java
import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;

public class Main {
    public static void main(String[] args) {
        
        // Conectar a MySQL (Pones tú usuario y clave)
        DB.configure(DatabaseConfig.mysql(
            "localhost",    // El servidor
            3306,           // El puerto
            "mi_tienda",    // Nombre de la base de datos
            "root",         // Usuario
            "123456"        // Contraseña
        ));

        System.out.println("¡Conectados a la Matrix!");
    }
}
```

### Si usas SQLite
Si prefieres algo rápido que guarda todo en un archivo local sin instalar servidores pesados, es aún más fácil:

```java
import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;

public class Main {
    public static void main(String[] args) {
        
        // Conectar a SQLite
        DB.configure(DatabaseConfig.sqlite("base_de_datos.db"));

    }
}
```

> [!TIP]
> **No olvides cerrar la puerta al salir:** Si tu programa es un *script* temporal que va a terminar, recuerda cerrar la conexión con `DB.close();` al final de tu `main()`. Si es una API web que funciona 24/7, ¡no la cierres!

¡Y eso es todo! Ya estás listo para ir a la siguiente sección y [Crear tu primer Modelo](modelos.md).
