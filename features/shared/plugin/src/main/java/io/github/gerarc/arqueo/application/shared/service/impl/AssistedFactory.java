package io.github.gerarc.arqueo.application.shared.service.impl;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;

/** Behind a factory interface: every call of its method runs the constructor with the call's arguments added. */
public final class AssistedFactory implements InvocationHandler {

    private final ConstructorPlan plan;
    private final List<Object> provided;

    public AssistedFactory(ConstructorPlan plan, List<Object> provided) {
        this.plan = plan;
        this.provided = List.copyOf(provided);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] arguments) {
        if (method.getDeclaringClass() == Object.class) {
            return switch (method.getName()) {
                case "equals" -> proxy == arguments[0];
                case "hashCode" -> System.identityHashCode(proxy);
                default -> "factory of " + plan;
            };
        }
        return plan.build(provided, arguments);
    }
}
