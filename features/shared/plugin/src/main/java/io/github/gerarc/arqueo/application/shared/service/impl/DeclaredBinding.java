package io.github.gerarc.arqueo.application.shared.service.impl;

import io.github.gerarc.arqueo.domain.shared.api.Binding;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.CONSTRUCTOR;

/** One binding being declared; hands the resulting recipe to the registry. */
public final class DeclaredBinding<T> implements Binding<T> {

    private final Class<T> target;
    private final Map<Class<?>, ExtensionPoint<?>> collected;
    private final KernelExtensions extensions;
    private final BiConsumer<List<Class<?>>, Function<List<Object>, ? extends T>> declare;

    public DeclaredBinding(Class<T> target, Map<Class<?>, ExtensionPoint<?>> collected, KernelExtensions extensions,
            BiConsumer<List<Class<?>>, Function<List<Object>, ? extends T>> declare) {
        this.target = target;
        this.collected = collected;
        this.extensions = extensions;
        this.declare = declare;
    }

    @Override
    public void with(Class<? extends T> implementation) {
        ConstructorPlan plan = new ConstructorPlan(implementation, List.of(), collected, extensions);
        construct(plan.needs(), provided -> target.cast(plan.build(provided, new Object[0])));
    }

    @Override
    public void creating(Class<?> implementation) {
        Method method = factoryMethod();
        if (!method.getReturnType().isAssignableFrom(implementation)) {
            throw new KernelException(CONSTRUCTOR,
                    implementation.getName() + " is not a " + method.getReturnType().getName());
        }
        ConstructorPlan plan = new ConstructorPlan(implementation, List.of(method.getParameterTypes()), collected,
                extensions);
        construct(plan.needs(), provided -> target.cast(Proxy.newProxyInstance(target.getClassLoader(),
                new Class<?>[] {target}, new AssistedFactory(plan, provided))));
    }

    @Override
    public void construct(List<Class<?>> needs, Function<List<Object>, ? extends T> factory) {
        declare.accept(needs, factory);
    }

    private Method factoryMethod() {
        List<Method> methods = Arrays.stream(target.getMethods())
                .filter(method -> Modifier.isAbstract(method.getModifiers())).toList();
        if (!target.isInterface() || methods.size() != 1) {
            throw new KernelException(CONSTRUCTOR, target.getName() + " is not an interface with one method");
        }
        return methods.getFirst();
    }
}
