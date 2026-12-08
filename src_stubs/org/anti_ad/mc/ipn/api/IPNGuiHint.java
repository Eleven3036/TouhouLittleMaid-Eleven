package org.anti_ad.mc.ipn.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Repeatable(IPNGuiHints.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface IPNGuiHint {
    IPNButton button();

    int horizontalOffset() default 0;

    int verticalOffset() default 0;

    int top() default 0;

    int bottom() default 0;

    int index() default -1;
}
