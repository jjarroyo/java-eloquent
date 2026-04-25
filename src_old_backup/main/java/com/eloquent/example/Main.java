package com.eloquent.example;

import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;
import com.eloquent.pagination.Paginator;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Runnable demo showing the full JavaEloquent API.
 * Uses SQLite in-memory for zero-setup testing.
 */
public class Main {

    public static void main(String[] args) {

        // ── 1. Configure DB (do this once at app startup) ──────────────────
        DB.configure(DatabaseConfig.sqlite(":memory:"));

        // ── 2. Create table ────────────────────────────────────────────────
        DB.rawExec("""
            CREATE TABLE IF NOT EXISTS users (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                name       TEXT NOT NULL,
                email      TEXT,
                age        INTEGER DEFAULT 0,
                active     INTEGER DEFAULT 1,
                password   TEXT,
                created_at TEXT,
                updated_at TEXT
            )
        """);

        // ── 3. INSERT via save() ───────────────────────────────────────────
        User alice = new User();
        alice.name      = "Alice";
        alice.email     = "alice@example.com";
        alice.age       = 28;
        alice.active    = true;
        alice.password  = "secret123";
        alice.createdAt = LocalDateTime.now();
        alice.save(); // INSERT — id auto-assigned
        System.out.println("Saved: " + alice + " | id=" + alice.id);

        User bob = new User();
        bob.name   = "Bob";
        bob.email  = "bob@example.com";
        bob.age    = 35;
        bob.active = false;
        bob.save();

        User carlos = new User();
        carlos.name   = "Carlos";
        carlos.email  = "carlos@example.com";
        carlos.age    = 22;
        carlos.active = true;
        carlos.save();

        // ── 4. all() ───────────────────────────────────────────────────────
        System.out.println("\n── all() ──");
        User.all().forEach(System.out::println);

        // ── 5. find() ─────────────────────────────────────────────────────
        System.out.println("\n── find(1) ──");
        User found = User.find(1);
        System.out.println(found);

        // ── 6. first() / last() ───────────────────────────────────────────
        System.out.println("\n── first() / last() ──");
        System.out.println("First: " + User.first());
        System.out.println("Last:  " + User.last());

        // ── 7. where() chain ──────────────────────────────────────────────
        System.out.println("\n── where active=true, age > 20, orderBy name ──");
        List<User> activos = User.where("active", true)
                                 .where("age", ">", 20)
                                 .orderBy("name")
                                 .get();
        activos.forEach(System.out::println);

        // ── 8. count() ────────────────────────────────────────────────────
        System.out.println("\n── count() ──");
        System.out.println("Total users: " + User.count());
        System.out.println("Active users: " + User.where("active", true).count());

        // ── 9. paginate() ─────────────────────────────────────────────────
        System.out.println("\n── paginate(page=1, perPage=2) ──");
        Paginator<User> page = User.paginate(1, 2);
        System.out.println(page);
        page.getData().forEach(System.out::println);
        System.out.println("Has next page: " + page.hasNextPage());

        // ── 10. UPDATE via save() ─────────────────────────────────────────
        System.out.println("\n── update alice ──");
        alice.name = "Alice Updated";
        alice.age  = 29;
        alice.save(); // UPDATE because already persisted
        System.out.println(User.find(alice.id));

        // ── 11. raw() ─────────────────────────────────────────────────────
        System.out.println("\n── raw query ──");
        List<User> byEmail = User.raw(
            "SELECT * FROM users WHERE email LIKE ?", "%example.com%");
        byEmail.forEach(System.out::println);

        // ── 12. toMap() ───────────────────────────────────────────────────
        System.out.println("\n── toMap() (password hidden) ──");
        System.out.println(alice.toMap());

        // ── 13. delete() ──────────────────────────────────────────────────
        System.out.println("\n── delete bob ──");
        bob.delete();
        System.out.println("After delete, count: " + User.count());

        // ── 14. destroy(id) ───────────────────────────────────────────────
        User.destroy(carlos.id);
        System.out.println("After destroy carlos, count: " + User.count());

        // ── 15. exists() ──────────────────────────────────────────────────
        System.out.println("exists active users: " + User.where("active", true).exists());
        System.out.println("exists age > 100:    " + User.where("age", ">", 100).exists());

        DB.close();
        System.out.println("\n✅ All demos passed!");
    }

    // Expose rawExec publicly for demo setup
    static void rawExec(String sql) {
        com.eloquent.connection.DB.rawExec(sql);
    }
}
