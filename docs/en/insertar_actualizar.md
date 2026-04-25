# Insert, Update & Delete

JavaEloquent was built so you don't have to write annoying `INSERT INTO` or `UPDATE` statements. You literally work by interacting with variables in Java.

## Saving to the Database (Insert)
To save a new user, you simply create one with `new`, fill in the data, and shout `.save()`.

```java
// 1. We instantiate a blank user
User newUser = new User();

// 2. We fill in the data
newUser.name = "George Perez";
newUser.email = "george@email.com";
newUser.age = 25;

// 3. We send it to the Database!
newUser.save();
```
*Tip: When calling `save()`, JavaEloquent is smart, and if the database generates an ID for it (Auto Increment), it will automatically assign it to your `newUser` variable!*

You can also create and insert it in a single line using `Map.of`:
```java
// Creates and saves to the database immediately
new User().create(Map.of(
    "name", "Anna Mary",
    "email", "anna@email.com"
));
```

## Updating Data
If the user already exists and you want to change some data (like their age), you fetch them from the database, change the variable, and call `.save()` again.

```java
// We search for the user with ID = 1
User george = new User().find(1);

// He had a birthday
george.age = 26;

// It gets updated in the database magically
george.save();
```

## Deleting someone
In the same intuitive way, if you want to get rid of a record from your DB, simply fetch it or create it with the exact ID, and hit `delete()`.

```java
// We fetch user 2
User philip = new User().find(2);

// We delete him from the database
philip.delete();

System.out.println("Goodbye Philip");
```

That's how easy you manage data! And I assure you everything is safe and free from "SQL Injection" danger.

Now let's see how to find the people we want in [Basic Queries](consultas_basicas.md).
