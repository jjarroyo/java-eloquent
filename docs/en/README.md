# JavaEloquent - Introduction

Hello! Welcome to the **JavaEloquent** documentation, a Java ORM inspired by **Laravel Eloquent**. If you've ever used Laravel (PHP), this will look very familiar. If you haven't, don't worry! This guide is written so simply that anyone can understand it step by step.

## What is JavaEloquent?
Imagine that interacting with your database (MySQL or SQLite) was as easy as speaking plain English.
Usually, in Java, to fetch a user's data you have to write long and ugly code like:
```sql
SELECT * FROM users WHERE id = 1;
// + 10 lines of Java code to connect and read the response...
```

With **JavaEloquent**, it all comes down to this:
```java
User myUser = new User().find(1);
```
Boom! You have the user. As simple as that.

## What is it for?
JavaEloquent is an **ORM** (Object-Relational Mapper). In simple words:
It converts your **Database Tables** into **Java Classes**, and each **Row** of that table into an **Object**.
* `users` Table = `User` Class
* Row 1 of the table = The `myUser` object holding name, age, email, etc.

## Where do I start?
We've made it super easy for you in the sidebar menu. Follow this order:
1. Go to **Database Configuration** to tell your project where your database is located.
2. Check out **Creating Models** to learn how to connect your tables to Java.
3. Start playing around in the **Basic Queries** section!

---

> [!TIP]
> **Pro Tip:** If you see code in this documentation that you need, just click the "Copy" button in the top right corner of the code blocks!
