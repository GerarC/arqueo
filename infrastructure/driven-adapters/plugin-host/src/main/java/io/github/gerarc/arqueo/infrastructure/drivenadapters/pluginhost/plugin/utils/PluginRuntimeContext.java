package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The context one plugin gets. It collects the contributions while the plugin registers (later calls fail) and hands
 * out a port only when the plugin declared the permission that goes with it.
 */
public final class PluginRuntimeContext implements PluginContext {

    private final Set<PluginPermission> declared;
    private final Map<Class<?>, PortGrant> grants;
    private final List<Contribution> contributions = new ArrayList<>();
    private boolean open = true;

    public PluginRuntimeContext(Set<PluginPermission> declared, Map<Class<?>, PortGrant> grants) {
        this.declared = Set.copyOf(declared);
        this.grants = grants;
    }

    @Override
    public void contribute(Contribution contribution) {
        if (!open) {
            throw new IllegalStateException("A plugin can only contribute while it registers");
        }
        contributions.add(java.util.Objects.requireNonNull(contribution, "contribution"));
    }

    @Override
    public Set<io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission> granted() {
        Set<io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission> contract = new java.util.LinkedHashSet<>();
        declared.forEach(permission ->
                contract.add(io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission.valueOf(permission.name())));
        return contract;
    }

    @Override
    public <T> T port(Class<T> type) {
        PortGrant grant = grants.get(type);
        if (grant == null) {
            throw new PluginPermissionException("The application does not offer " + type.getName() + " to plugins");
        }
        if (!declared.contains(grant.permission())) {
            throw new PluginPermissionException(type.getName() + " needs the permission " + grant.permission());
        }
        return type.cast(grant.port());
    }

    /** Ends the registration: the collected contributions, and no more can be added. */
    public List<Contribution> close() {
        open = false;
        return List.copyOf(contributions);
    }
}
