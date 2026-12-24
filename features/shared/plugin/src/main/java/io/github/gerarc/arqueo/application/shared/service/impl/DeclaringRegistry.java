package io.github.gerarc.arqueo.application.shared.service.impl;

import io.github.gerarc.arqueo.application.shared.handler.ExtensionRegistry;
import io.github.gerarc.arqueo.application.shared.utils.models.Recipe;
import io.github.gerarc.arqueo.application.shared.utils.models.Step;
import io.github.gerarc.arqueo.domain.shared.api.Binding;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.spi.ContributionListener;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_DUPLICATE;

/** Records what one plugin declares. Nothing runs until the plugin is assembled. */
public final class DeclaringRegistry implements Registry {

    private final String pluginId;
    private final ExtensionRegistry extensions;
    private final KernelExtensions live;
    private final Map<Class<?>, ExtensionPoint<?>> collected = new LinkedHashMap<>();
    private final Map<Class<?>, Recipe<?>> recipes = new LinkedHashMap<>();
    private final List<Step> steps = new ArrayList<>();
    private final List<Step> lastSteps = new ArrayList<>();
    private final Set<String> contributedPoints = new LinkedHashSet<>();
    private final Set<String> listenedPoints = new LinkedHashSet<>();

    public DeclaringRegistry(String pluginId, ExtensionRegistry extensions) {
        this.pluginId = pluginId;
        this.extensions = extensions;
        this.live = new KernelExtensions(extensions);
    }

    @Override
    public <T> Binding<T> provide(Class<T> type) {
        return binding(type, (needs, factory) -> add(new Recipe<>(type, needs, factory, true)));
    }

    @Override
    public <T> Binding<T> bind(Class<T> type) {
        return binding(type, (needs, factory) -> add(new Recipe<>(type, needs, factory, false)));
    }

    @Override
    public <T> Binding<T> contribute(ExtensionPoint<T> point) {
        return binding(point.type(), (needs, factory) -> {
            contributedPoints.add(point.id());
            steps.add(new Step(needs, args -> extensions.contribute(pluginId, point, factory.apply(args))));
        });
    }

    @Override
    public <T> void collect(ExtensionPoint<T> point) {
        collected.put(point.type(), point);
    }

    private <T> Binding<T> binding(Class<T> type,
            BiConsumer<List<Class<?>>, Function<List<Object>, ? extends T>> declare) {
        return new DeclaredBinding<>(type, collected, live, declare);
    }

    @Override
    public <T> void listen(ExtensionPoint<T> point, ContributionListener<T> listener) {
        listenedPoints.add(point.id());
        steps.add(new Step(List.of(), args -> extensions.listen(pluginId, point, listener)));
    }

    @Override
    public <A> void onStart(Class<A> type, Consumer<? super A> action) {
        lastSteps.add(new Step(List.of(type), args -> action.accept(type.cast(args.getFirst()))));
    }

    private void add(Recipe<?> recipe) {
        if (recipes.putIfAbsent(recipe.type(), recipe) != null) {
            throw new KernelException(SERVICE_DUPLICATE, recipe.type().getName() + " is declared twice by " + pluginId);
        }
    }

    /** By type, in declaration order. */
    public Map<Class<?>, Recipe<?>> recipes() {
        return recipes;
    }

    /** What runs after the services are in place: contributions, listeners and subscriptions, then the start actions. */
    public List<Step> steps() {
        return Stream.concat(steps.stream(), lastSteps.stream()).toList();
    }

    /** The types the plugin needs from others. */
    public Set<Class<?>> externalNeeds() {
        Set<Class<?>> needs = new LinkedHashSet<>();
        recipes.values().forEach(recipe -> needs.addAll(recipe.needs()));
        steps().forEach(step -> needs.addAll(step.needs()));
        needs.removeAll(recipes.keySet());
        return needs;
    }

    public Set<String> contributedPoints() {
        return contributedPoints;
    }

    public Set<String> listenedPoints() {
        return listenedPoints;
    }
}
