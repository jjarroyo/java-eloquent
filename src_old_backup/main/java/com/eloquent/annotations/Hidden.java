package com.eloquent.annotations;

import java.lang.annotation.*;

/** Fields annotated with @Hidden are excluded from SELECT * and toMap() results. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Hidden {}
