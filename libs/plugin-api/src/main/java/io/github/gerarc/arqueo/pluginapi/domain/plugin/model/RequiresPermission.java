package io.github.gerarc.arqueo.pluginapi.domain.plugin.model;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The permission a plugin must declare in its manifest to receive a port of the application. Every port a plugin can
 * ask for with {@code PluginContext.port} carries it, so the port itself says what it needs.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RequiresPermission {

    PluginPermission value();
}
