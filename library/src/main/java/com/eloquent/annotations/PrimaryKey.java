package com.eloquent.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface PrimaryKey {
    String value() default "id";  // column name in DB
    boolean autoIncrement() default true;
}
