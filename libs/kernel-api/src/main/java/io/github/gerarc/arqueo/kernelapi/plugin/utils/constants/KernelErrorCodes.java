package io.github.gerarc.arqueo.kernelapi.plugin.utils.constants;

/** Stable error codes of the kernel; the user interface translates them. */
public final class KernelErrorCodes {

    private KernelErrorCodes() {
    }

    public static final String DUPLICATE_PLUGIN = "kernel.duplicatePlugin";
    public static final String UNKNOWN_PLUGIN = "kernel.unknownPlugin";
    public static final String MISSING_DEPENDENCY = "kernel.missingDependency";
    public static final String DEPENDENCY_CYCLE = "kernel.dependencyCycle";
    public static final String DEPENDENCY_FAILED = "kernel.dependencyFailed";
    public static final String START_FAILED = "kernel.startFailed";
    public static final String SERVICE_MISSING = "kernel.serviceMissing";
    public static final String SERVICE_NOT_DECLARED = "kernel.serviceNotDeclared";
    public static final String SERVICE_DUPLICATE = "kernel.serviceDuplicate";
    public static final String SERVICE_NOT_INTERFACE = "kernel.serviceNotInterface";
    public static final String SERVICE_DENIED = "kernel.serviceDenied";
    public static final String CONTRIBUTION_TYPE = "kernel.contributionType";
}
