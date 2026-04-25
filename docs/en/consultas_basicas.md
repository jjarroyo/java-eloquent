# Basic Queries

Searching for things in your database is usually a headache, but not with JavaEloquent! Let's see how to find the users we saved in previous lessons in the easiest way possible.

## `find(id)`: Finding someone by their ID
This is the action you will use the most. It is used to fetch a single row of information if you know its "code" or ID number.

```java
// Find me the user that is number 5 in the table
User peter = new User().find(5);

System.out.println("I found " + peter.name);
```
*If user number 5 does not exist, `peter` will be `null` (empty).*

## `findOrFail(id)`: Find or Die
Same as the one above, but if it doesn't find user number 5, instead of returning `null`, it will **throw an Error (Exception)** automatically. Very useful for showing "404 Not Found" error pages.

```java
User anna = new User().findOrFail(5);
```

## `all()`: Fetch absolutely everyone
If you want to see the entire phone book or all the products.

```java
// Returns a List of users
List<User> everyone = new User().all();

// Count how many there are
System.out.println("We have " + everyone.size() + " users in total.");
```

## `first()` and `last()`: The first and the last
Sometimes you just want to grab the very first element in your table, or the last one that was registered.

```java
User oldest = new User().first();
User newest = new User().last();
```

## `where(column, value)`: The Magic Searcher
What if you want to search by email or age instead of the ID? That's what `where()` is for.

```java
// "Bring me the one with this email, and from the list give me the first one that pops up"
User searched = new User().query()
                        .where("email", "peter@email.com")
                        .first();
```

You can also use logical signs: **Greater than `>`, Less than `<`, etc**.

```java
// Bring me EVERYONE older than 18
List<User> adults = new User().query()
                               .where("age", ">", 18)
                               .get(); // get() means "execute and give me the list"
```

## Counting how many there are: `count()`
```java
long amountOfAnnas = new User().query()
                             .where("name", "Anna")
                             .count();
```

Super easy, right? You are ready for more pro stuff in our [Advanced Queries](consultas_avanzadas.md)!
