# Configuration and Connection

Before we can do any magic, we need to tell JavaEloquent where your Database is located. Don't panic, it's just one line of code!

## Step 1: Configure the Connection

At the beginning of your program (usually in your `main` method), you must call `DB.configure(...)`. 

### If you use MySQL
You do it like this, passing the Server, Port, Database, User, and Password:

```java
import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;

public class Main {
    public static void main(String[] args) {
        
        // Connect to MySQL (Put your user and password)
        DB.configure(DatabaseConfig.mysql(
            "localhost",    // The server
            3306,           // The port
            "my_store",     // Database name
            "root",         // User
            "123456"        // Password
        ));

        System.out.println("Connected to the Matrix!");
    }
}
```

### If you use SQLite
If you prefer something quick that saves everything in a local file without installing heavy servers, it's even easier:

```java
import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;

public class Main {
    public static void main(String[] args) {
        
        // Connect to SQLite
        DB.configure(DatabaseConfig.sqlite("database.db"));

    }
}
```

> [!TIP]
> **Don't forget to close the door when you leave:** If your program is a temporary *script* that will finish, remember to close the connection with `DB.close();` at the end of your `main()`. If it's a web API that runs 24/7, don't close it!

And that's it! You are ready to go to the next section and [Create your first Model](modelos.md).
