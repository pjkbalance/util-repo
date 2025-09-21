package com.balance.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ExcelSheet {
    String value() default "tmp";

    String sheetName() default "";

    boolean needIndex() default false;

    boolean needTitle() default true;
}