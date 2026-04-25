package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;
import com.eloquent.model.Model;
import com.eloquent.pagination.Paginator;

import java.util.*;

/**
 * Verifies ORM logic without needing a DB connection:
 * - Table name resolution (annotation + convention)
 * - Column name resolution
 * - PK detection
 * - QueryBuilder SQL generation
 * - Paginator metadata
 * - toMap() + @Hidden exclusion
 */
public class VerifyORM {

    // ── Test models ─────────────────────────────────────────────────────────

    @Table("products")
    static class Product extends EloquentModel<Product> {
        @PrimaryKey("id") public Long   id;
        @Column("product_name") public String name;
        public double price;
        public int    stock;
        @Hidden public String secretCode;

        public static QueryBuilder<Product> where(String col, Object val) { return where(Product.class, col, val); }
        public static QueryBuilder<Product> where(String col, String op, Object val) { return where(Product.class, col, op, val); }
    }

    // No @Table — should resolve to "user_profiles"
    static class UserProfile extends EloquentModel<UserProfile> {
        @PrimaryKey public Long   id;
        public String firstName;
        public String lastName;
    }

    // ── Tests ────────────────────────────────────────────────────────────────

    public static void main(String[] args) throws Exception {
        int passed = 0;
        int failed = 0;

        // 1. Table from @Table annotation
        String t = Model.resolveTable(Product.class);
        passed += check("@Table annotation → 'products'", t.equals("products"), t);

        // 2. Table from convention (camelCase → snake_case + plural)
        String t2 = Model.resolveTable(UserProfile.class);
        passed += check("Convention UserProfile → 'user_profiles'", t2.equals("user_profiles"), t2);

        // 3. @Column annotation
        var nameField = Product.class.getDeclaredField("name");
        String col = Model.resolveColumn(nameField);
        passed += check("@Column override → 'product_name'", col.equals("product_name"), col);

        // 4. Convention column (camelCase field)
        var firstField = UserProfile.class.getDeclaredField("firstName");
        String col2 = Model.resolveColumn(firstField);
        passed += check("Convention firstName → 'first_name'", col2.equals("first_name"), col2);

        // 5. @PrimaryKey field detection
        var pk = Model.resolvePkField(Product.class);
        passed += check("@PrimaryKey detected on Product.id", pk != null && pk.getName().equals("id"),
                        pk != null ? pk.getName() : "null");

        // 6. @Hidden field excluded from getMappableFields
        var fields = Model.getMappableFields(Product.class);
        boolean hiddenExcluded = fields.stream().noneMatch(f -> f.getName().equals("secretCode"));
        passed += check("@Hidden field excluded from mappable", hiddenExcluded,
                        "fields=" + fields.stream().map(f -> f.getName()).toList());

        // 7. QueryBuilder SQL generation — simple where
        QueryBuilder<Product> qb = Product.where("price", ">", 100.0);
        String sql = qb.buildSelect();
        passed += check("where() generates correct SQL",
                        sql.contains("WHERE price > ?") && sql.contains("FROM products"), sql);

        // 8. Chained where + orderBy + limit
        QueryBuilder<Product> qb2 = Product.where("stock", ">", 0)
                                           .where("price", "<", 500.0)
                                           .orderBy("price")
                                           .limit(10);
        String sql2 = qb2.buildSelect();
        passed += check("Chained where+order+limit SQL",
                        sql2.contains("WHERE stock > ?")
                        && sql2.contains("AND price < ?")
                        && sql2.contains("ORDER BY price ASC")
                        && sql2.contains("LIMIT 10"), sql2);

        // 9. orWhere
        QueryBuilder<Product> qb3 = Product.where("stock", 0).orWhere("stock", "<", 0);
        String sql3 = qb3.buildSelect();
        passed += check("orWhere SQL", sql3.contains("OR stock < ?"), sql3);

        // 10. Bindings count matches placeholders
        QueryBuilder<Product> qb4 = Product.where("price", ">", 10.0)
                                           .where("stock", ">", 5);
        long placeholders = qb4.buildSelect().chars().filter(c -> c == '?').count();
        int  bindings     = qb4.getBindings().size();
        passed += check("Bindings count == placeholder count",
                        placeholders == bindings, "placeholders=" + placeholders + " bindings=" + bindings);

        // 11. Paginator metadata
        Paginator<Product> page = new Paginator<>(List.of(), 2, 10, 35);
        passed += check("Paginator lastPage = ceil(35/10) = 4", page.getLastPage() == 4, "lastPage=" + page.getLastPage());
        passed += check("Paginator hasNextPage on page 2/4", page.hasNextPage(), "");
        passed += check("Paginator hasPrevPage on page 2", page.hasPrevPage(), "");

        // 12. Paginator last page has no next
        Paginator<Product> lastPage = new Paginator<>(List.of(), 4, 10, 35);
        passed += check("Paginator no next on last page", !lastPage.hasNextPage(), "");

        // 13. toMap excludes @Hidden
        Product p = new Product();
        p.name       = "Widget";
        p.price      = 9.99;
        p.secretCode = "TOP_SECRET";
        Map<String, Object> map = p.toMap();
        passed += check("toMap() excludes @Hidden field",
                        !map.containsKey("secret_code") && map.containsKey("product_name"), map.keySet().toString());

        // 14. selectCols override
        QueryBuilder<Product> qb5 = Product.where("stock", ">", 0).select("id", "product_name");
        String sql5 = qb5.buildSelect();
        passed += check("select() overrides columns", sql5.startsWith("SELECT id, product_name"), sql5);

        // 15. whereIn SQL
        QueryBuilder<Product> qb6 = Product.where("stock", ">", 0)
                                           .whereIn("id", List.of(1, 2, 3));
        String sql6 = qb6.buildSelect();
        passed += check("whereIn generates IN (?,?,?)", sql6.contains("IN (?, ?, ?)"), sql6);

        // ── Summary ──────────────────────────────────────────────────────────
        System.out.println("\n═══════════════════════════════════");
        System.out.println(" Results: " + passed + " passed, " + failed + " failed");
        System.out.println("═══════════════════════════════════");
        if (failed == 0) System.out.println("✅ All tests passed!");
        else System.exit(1);
    }

    static int check(String name, boolean condition, String detail) {
        if (condition) {
            System.out.println("  ✅ " + name);
            return 1;
        } else {
            System.out.println("  ❌ FAIL: " + name + " | got: " + detail);
            return 0;
        }
    }
}
