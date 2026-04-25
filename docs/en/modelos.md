# Creating Models

Here is the heart of JavaEloquent! A "Model" is simply a Java class that represents a table in your Database.

## Your First Model
Imagine you have a table named `users` in the database with columns like `id`, `name`, and `email`. Your model would look exactly like this:

```java
import com.eloquent.model.EloquentModel;
import com.eloquent.annotations.Table;
import com.eloquent.annotations.PrimaryKey;

// We tell it the name of the table in the DB
@Table("users")
public class User extends EloquentModel<User> {

    // If your primary key is not named "id", you can specify it like this:
    @PrimaryKey("id")
    public int id;
    
    // And here you place the columns of your table
    public String name;
    public String email;
    public int age;
}
```

### Explaining simply:
- **`extends EloquentModel<User>`:** This phrase is mandatory. It gives magic superpowers to your class (the ability to save, search, delete).
- **`@Table("users")`:** If you have a table with a weird name, here you tell it how to look for it. If you don't put this, it smartly assumes your `User` class looks for a `users` table.
- **The variables (`public String name;`):** Must be named **exactly** like the columns in your database. No need to use tedious Getters and Setters!

## Hiding Fields
Sometimes you want to fetch a user from the DB but you **don't** want their password to be shown if you convert it to text or send it over the internet. For that, use `@Hidden`:

```java
import com.eloquent.annotations.Hidden;

public class User extends EloquentModel<User> {
    public String email;
    
    @Hidden
    public String password; // JavaEloquent hides it
}
```

That's it! You have created the bridge between Java and your Table. What can we do now? Go to the [Insert, Update & Delete](insertar_actualizar.md) section to find out.
