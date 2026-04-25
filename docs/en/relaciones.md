# Relationships between tables

In a real database, things don't exist on their own. *Users* have *Comments*, and *Articles* have an *Author*.
Connecting these tables with pure logic using SQL code is extremely boring. In JavaEloquent, it is done with friendly methods that explain what one is to the other.

## 1. HasOne: "Has only One"
A "User" can only have one "Profile" (social media biography). This is how they connect:

Imagine the `User` class, you put a method in it saying that he "Has One" Profile:
```java
// In your User.java file
public class User extends EloquentModel<User> {
    public String name;

    // Here we teach JavaEloquent about the connection:
    public Profile profile() {
        // hasOne(ClassItRelatesTo.class)
        return hasOne(Profile.class);
    }
}
```
**How is it used?**
```java
User george = new User().find(1);
Profile georgesProfile = george.profile(); // Boom! magic.

System.out.println("His biography is: " + georgesProfile.bio);
```
*(For this to work, your `profiles` table in the Database must have a column named `user_id`).*

## 2. HasMany: "Has Many"
A "User" can have many "Posts" (Blog articles) written by them.

```java
// In your User.java file
public class User extends EloquentModel<User> {

    // He has maaaany articles:
    public List<Post> posts() {
        return hasMany(Post.class);
    }
}
```
**How is it used?**
```java
User anna = new User().find(2);

// It returns a List with all the articles that Anna has written
List<Post> annasArticles = anna.posts();

for(Post p : annasArticles) {
    System.out.println("Anna wrote: " + p.title);
}
```
*(Again, your `posts` table must have a `user_id`).*

## 3. BelongsTo: "Belongs To..."
This is the reverse of the previous ones. If you are looking at an **Article**, how do you know who its **User (Owner)** is? It "Belongs To" a User.

```java
// In your Post.java file
public class Post extends EloquentModel<Post> {
    public String title;
    public int user_id; // Column in DB that says who the owner is

    // This Post belongs to a specific user
    public User author() {
        return belongsTo(User.class);
    }
}
```
**How is it used?**
```java
Post theLastPost = new Post().last();
User theOneWhoWroteIt = theLastPost.author();

System.out.println("This article was written by: " + theOneWhoWroteIt.name);
```

### See how simple it is?
JavaEloquent does almost all the dirty work for you, automatically looking for the word `_id` to connect the tables. This way you avoid creating long `JOINS` and `SELECTS` to know whose thing is whose.

## 4. Filter by Relationships (has, whereHas)
Sometimes you don't need to get the data of the relationship, but rather **filter your results** based on whether that relationship exists or not.

### `has` and `doesntHave`
They allow you to fetch records that have (or do not have) at least one related record.

```java
// Get all Users who DO have written at least one Post
List<User> writers = User.query()
    .has("posts", "user_id")
    .get();

// Get Users who DO NOT have posts (ghosts)
List<User> ghosts = User.query()
    .doesntHave("posts", "user_id")
    .get();
```

### `whereHas` and `whereDoesntHave`
They allow you to be more specific. They are used to fetch records that have a relationship **that meets certain conditions**.

```java
// Get Users who have at least one Post that is "published"
List<User> publishedAuthors = User.query()
    .whereHas("posts", "user_id", query -> query.where("published", true))
    .get();
```

---

Congratulations! You have finished the express documentation for JavaEloquent. Happy coding!
