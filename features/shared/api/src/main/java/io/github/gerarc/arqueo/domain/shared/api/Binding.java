package io.github.gerarc.arqueo.domain.shared.api;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * How something is built. Usually the kernel reads the only public constructor of a class and passes it what its
 * parameters ask for; {@code from} is for what a constructor cannot express. Either way the kernel knows what is needed
 * before building anything.
 */
public interface Binding<T> {

    /** Built by the class's constructor. */
    void with(Class<? extends T> implementation);

    /**
     * For a factory interface with one method: each call to it builds the class, taking from the call the parameters of
     * the types the method declares and from the kernel the others.
     */
    void creating(Class<?> implementation);

    /** The kernel's entry point for the factories below. */
    void construct(List<Class<?>> needs, Function<List<Object>, ? extends T> factory);

    default void instance(T value) {
        construct(List.of(), args -> value);
    }

    default void from(Supplier<? extends T> factory) {
        construct(List.of(), args -> factory.get());
    }

    default <A> void from(Class<A> a, Function<A, ? extends T> factory) {
        construct(List.of(a), args -> factory.apply(a.cast(args.getFirst())));
    }

    default <A, B> void from(Class<A> a, Class<B> b, BiFunction<A, B, ? extends T> factory) {
        construct(List.of(a, b), args -> factory.apply(a.cast(args.getFirst()), b.cast(args.get(1))));
    }
}
