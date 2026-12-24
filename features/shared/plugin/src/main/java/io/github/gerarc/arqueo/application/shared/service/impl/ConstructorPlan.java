package io.github.gerarc.arqueo.application.shared.service.impl;

import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.CONSTRUCTOR;

/** How to call the only public constructor of a class: where each of its parameters comes from. */
public final class ConstructorPlan {

    private final Constructor<?> constructor;
    private final List<Class<?>> needs = new ArrayList<>();
    private final List<BiFunction<List<Object>, Object[], Object>> sources = new ArrayList<>();

    /**
     * @param late      types that arrive with each call instead of being injected
     * @param collected extension points by their element type, for parameters that are lists of contributions
     */
    public ConstructorPlan(Class<?> implementation, List<Class<?>> late,
            Map<Class<?>, ExtensionPoint<?>> collected, KernelExtensions extensions) {
        Constructor<?>[] constructors = implementation.getConstructors();
        if (constructors.length != 1) {
            throw new KernelException(CONSTRUCTOR,
                    implementation.getName() + " needs exactly one public constructor, has " + constructors.length);
        }
        this.constructor = constructors[0];
        Type[] generic = constructor.getGenericParameterTypes();
        Class<?>[] raw = constructor.getParameterTypes();
        for (int i = 0; i < raw.length; i++) {
            sources.add(source(raw[i], generic[i], late, collected, extensions));
        }
    }

    private BiFunction<List<Object>, Object[], Object> source(Class<?> raw, Type generic, List<Class<?>> late,
            Map<Class<?>, ExtensionPoint<?>> collected, KernelExtensions extensions) {
        int fromCall = late.indexOf(raw);
        if (fromCall >= 0) {
            return (provided, call) -> call[fromCall];
        }
        if (raw == List.class && generic instanceof ParameterizedType list) {
            Type element = list.getActualTypeArguments()[0];
            Class<?> elementClass = element instanceof ParameterizedType nested
                    ? (Class<?>) nested.getRawType()
                    : element instanceof Class<?> plain ? plain : null;
            ExtensionPoint<?> point = elementClass == null ? null : collected.get(elementClass);
            if (point != null) {
                return (provided, call) -> extensions.live(point);
            }
        }
        int index = needs.size();
        needs.add(raw);
        return (provided, call) -> provided.get(index);
    }

    /** What the kernel must inject, in the order {@link #build} expects it. */
    public List<Class<?>> needs() {
        return List.copyOf(needs);
    }

    public Object build(List<Object> provided, Object[] call) {
        Object[] arguments = sources.stream().map(source -> source.apply(provided, call)).toArray();
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (e.getCause() instanceof Error error) {
                throw error;
            }
            throw new KernelException(CONSTRUCTOR, constructor.getName() + " failed: " + e.getCause());
        } catch (InstantiationException | IllegalAccessException e) {
            throw new KernelException(CONSTRUCTOR, constructor.getName() + " cannot be called: " + e);
        }
    }

    @Override
    public String toString() {
        return constructor.getName() + Arrays.toString(constructor.getParameterTypes());
    }
}
