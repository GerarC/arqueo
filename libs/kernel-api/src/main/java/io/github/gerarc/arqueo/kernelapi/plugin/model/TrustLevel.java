package io.github.gerarc.arqueo.kernelapi.plugin.model;

/** How far the kernel trusts a plugin: it decides the policy around the services the plugin asks for. */
public enum TrustLevel {
    /** Shipped with the application and verified by the build. */
    SYSTEM,
    /** Added by the user: approved by hash and served through scoped, audited ports. */
    USER
}
