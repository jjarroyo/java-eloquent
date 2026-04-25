// ── @Table ──────────────────────────────────────────────────────────────────
package com.eloquent.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Table {
    String value();
}
