# JavaEloquent 🗄️

> Un ORM estilo Laravel Eloquent para Java / JavaFX, **inspirado en el Eloquent de Laravel**.  
> Modelos que extienden `EloquentModel<T>` y listo — sin XML, sin boilerplate, sin queries manuales.

## Elige tu idioma | Choose your language:
- [🇪🇸 Español](#español)
- [🇬🇧 English](#english)

---

<a id="español"></a>
# Español

## Instalación

Copia `java-eloquent-1.0.0.jar` a tu proyecto y agrega el driver JDBC correspondiente:

**Maven:**
```xml
<!-- SQLite -->
<dependency>
  <groupId>org.xerial</groupId>
  <artifactId>sqlite-jdbc</artifactId>
  <version>3.45.3.0</version>
</dependency>

<!-- MySQL -->
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <version>8.3.0</version>
</dependency>

<!-- PostgreSQL -->
<dependency>
  <groupId>org.postgresql</groupId>
  <artifactId>postgresql</artifactId>
  <version>42.7.3</version>
</dependency>
```

---

## Configuración Básica

```java
// SQLite
DB.configure(DatabaseConfig.sqlite("mi_app.db"));

// MySQL
DB.configure(DatabaseConfig.mysql("localhost", 3306, "mi_db", "root", "secreto"));

// PostgreSQL
DB.configure(DatabaseConfig.postgres("localhost", 5432, "mi_db", "admin", "secreto"));
```

---

## Quick Start (Uso Rápido)

```java
// 1. Define tu Modelo
@Table("users")
public class User extends EloquentModel<User> {
    @PrimaryKey
    public Long id;
    public String name;
    public String email;
}

// 2. Úsalo como en Laravel
User u = new User();
u.name = "Jorge";
u.email = "jorge@mail.com";
u.save(); // ¡Insertado en la BD!

// Buscar y actualizar
User jorge = new User().where("email", "jorge@mail.com").first();
jorge.name = "Jorge Dev";
jorge.save(); // ¡Actualizado!

// Obtener todos
List<User> todos = new User().all();
```

---

## Documentación Completa

JavaEloquent cuenta con soporte completo para:
- Query Builder fluente (`where`, `join`, `orderBy`, `limit`, etc.)
- Relaciones (`hasOne`, `hasMany`, `belongsTo`, `belongsToMany`, etc.)
- Filtros por relaciones (`has`, `whereHas`, `doesntHave`)
- Paginación (`paginate()`)
- Soft Deletes y Timestamps automáticos.
- Eager Loading (`with()`) para evitar el problema N+1.
- Migraciones y Schema Builder.

**👉 [Ver toda la documentación en Español aquí](./docs/index.html)**

<br><br><br>

---

<a id="english"></a>
# English

## Installation

Copy `java-eloquent-1.0.0.jar` to your project and add the corresponding JDBC driver:

**Maven:**
```xml
<!-- SQLite -->
<dependency>
  <groupId>org.xerial</groupId>
  <artifactId>sqlite-jdbc</artifactId>
  <version>3.45.3.0</version>
</dependency>

<!-- MySQL -->
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <version>8.3.0</version>
</dependency>

<!-- PostgreSQL -->
<dependency>
  <groupId>org.postgresql</groupId>
  <artifactId>postgresql</artifactId>
  <version>42.7.3</version>
</dependency>
```

---

## Basic Configuration

```java
// SQLite
DB.configure(DatabaseConfig.sqlite("my_app.db"));

// MySQL
DB.configure(DatabaseConfig.mysql("localhost", 3306, "my_db", "root", "secret"));

// PostgreSQL
DB.configure(DatabaseConfig.postgres("localhost", 5432, "my_db", "admin", "secret"));
```

---

## Quick Start

```java
// 1. Define your Model
@Table("users")
public class User extends EloquentModel<User> {
    @PrimaryKey
    public Long id;
    public String name;
    public String email;
}

// 2. Use it like in Laravel
User u = new User();
u.name = "George";
u.email = "george@mail.com";
u.save(); // Inserted into the DB!

// Search and update
User george = new User().where("email", "george@mail.com").first();
george.name = "George Dev";
george.save(); // Updated!

// Get all
List<User> all = new User().all();
```

---

## Full Documentation

JavaEloquent has full support for:
- Fluent Query Builder (`where`, `join`, `orderBy`, `limit`, etc.)
- Relationships (`hasOne`, `hasMany`, `belongsTo`, `belongsToMany`, etc.)
- Relationship filters (`has`, `whereHas`, `doesntHave`)
- Pagination (`paginate()`)
- Automatic Soft Deletes and Timestamps.
- Eager Loading (`with()`) to avoid the N+1 problem.
- Migrations and Schema Builder.

**👉 [View the full documentation in English here](./docs/index.html#/en/)**

---

*JavaEloquent — made with ❤️ for JavaFX and Java Backend*
