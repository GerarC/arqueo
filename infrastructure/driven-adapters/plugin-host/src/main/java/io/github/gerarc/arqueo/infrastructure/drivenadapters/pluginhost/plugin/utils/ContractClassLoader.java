package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.VISIBLE_PACKAGES;

/**
 * The parent of every plugin's class loader. It shows a plugin the Java platform, JavaFX and the plugin contract, and
 * nothing else of the application: the domain, the application and the adapters are not reachable, so a plugin cannot
 * depend on them even by accident, and the contract is the only thing it can ever be broken by.
 */
public final class ContractClassLoader extends ClassLoader {

    private final ClassLoader application;
    private final List<String> visible;

    public ContractClassLoader(ClassLoader application) {
        this(application, VISIBLE_PACKAGES);
    }

    public ContractClassLoader(ClassLoader application, List<String> visible) {
        super(ClassLoader.getPlatformClassLoader());
        this.application = application;
        this.visible = List.copyOf(visible);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        for (String prefix : visible) {
            if (name.startsWith(prefix)) {
                return application.loadClass(name);
            }
        }
        return super.loadClass(name, resolve);
    }
}
