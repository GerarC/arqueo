package io.github.gerarc.arqueo.kernelapi.plugin.model;

/** Where a plugin is in its life. */
public enum PluginState {
    /** Known to the kernel but not running. */
    STOPPED,
    /** Started and serving. */
    RUNNING,
    /** Could not start or was cut off; the status carries the reason. */
    FAILED
}
