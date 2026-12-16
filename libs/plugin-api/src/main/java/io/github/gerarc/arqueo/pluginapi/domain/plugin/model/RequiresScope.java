package io.github.gerarc.arqueo.pluginapi.domain.plugin.model;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a port that is not handed out whole by a permission but answers according to the scopes a plugin declared
 * (see {@code PluginApiConstants.ATTRIBUTE_SCOPES}). A plugin gets the port when it declared at least one scope that
 * starts with the prefix; what each call may do is decided per call from the scopes.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RequiresScope {

    /** What a declared scope starts with, for example {@code data:}. */
    String value();
}
