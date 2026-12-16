package io.github.gerarc.arqueo.domain.plugin.model;

/** What happened to a plugin JAR the last time it was loaded or stopped. */
public enum PluginStatus {
    /** Approved and compatible: what it contributes is in use. */
    LOADED,
    /** Found but not approved by the user: none of its code was run. */
    PENDING_APPROVAL,
    /** Built for another version of the plugin contract, or it asks for a permission this version does not know. */
    INCOMPATIBLE_API,
    /** One of the ids it contributes is already taken (by the application or by another plugin). */
    CONFLICT,
    /** Approved but it could not be loaded, or it contributes nothing. */
    FAILED
}
