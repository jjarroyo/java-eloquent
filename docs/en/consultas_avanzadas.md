# Advanced Queries

Sometimes `find()` and `where()` are not enough and we need to apply a little more power. JavaEloquent has the tools to achieve this very easily!

## Searching for several at the same time: `whereIn()`
Instead of making many giant `if` statements or searching one by one repeatedly, you can ask the DB: *"Bring me the users whose ID is 1, 2, or 5"*.

```java
List<Integer> searchThese = List.of(1, 2, 5);

List<User> myGroup = new User().query()
                               .whereIn("id", searchThese)
                               .get();
```

## Searching by range: `whereBetween()`
If you have an e-commerce store and want to search for products by a price range (e.g., between $10 and $50).

```java
List<Product> cheapOnes = new Product().query()
                                 .whereBetween("price", 10, 50)
                                 .get();
```

## Searching by part of a text: `whereLike()`
If you want to create a search bar for a person to type `"geo"` and it brings up `"George"` or `"Georgetown"`. You use `%` as a wildcard (which means "any text here").

```java
// Search for everyone whose email ends in ".com"
List<User> comUsers = new User().query()
                                   .whereLike("email", "%.com")
                                   .get();

// Or if we look for someone who has "geo" anywhere in their name: "%geo%"
```

## OR: "This OR that"
You can combine searches. For example: Must be older than 18 **OR** must be an administrator.

```java
List<User> users = new User().query()
                                 .where("age", ">", 18)
                                 .orWhere("role", "admin")
                                 .get();
```

## Sorting results: `orderBy()`, `latest()` and `oldest()`
You wouldn't want your blog articles to appear out of order, right?

```java
// Bring everything sorted alphabetically from A-Z
List<Product> prod = new Product().query().orderBy("name").get();

// Bring sorted from Z-A
List<Product> prodReverse = new Product().query().orderByDesc("name").get();

// "latest()" brings the most recently added ones first (sorted by date).
List<Post> recent = new Post().query().latest().get(); 
```

## Pagination: Don't blow up your server
If you have 100,000 users and you do `.all()`, your computer will blow up. For that, there is `paginate(page, amountPerPage)`.

```java
// "Give me page 2, and let each page have 10 elements"
Paginator<User> paginatedUsers = new User().paginate(2, 10);

// This is how you pass the raw data to the user
List<User> list10Users = paginatedUsers.getData();

// This is how you tell them how many pages there are in total
long totalDocuments = paginatedUsers.getTotal();
```

Now that you know how to search like a professional Hacker, let's go to the final level! [Relationships between tables](relaciones.md).
