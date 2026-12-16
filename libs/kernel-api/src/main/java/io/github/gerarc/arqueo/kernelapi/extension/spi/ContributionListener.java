package io.github.gerarc.arqueo.kernelapi.extension.spi;

/**
 * How the owner of an extension point learns about contributions. Contributions that exist when the owner starts
 * listening arrive first, as if they had just been added.
 *
 * @param <T> the type of a contribution
 */
public interface ContributionListener<T> {

    /** A plugin contributed. */
    void added(T contribution);

    /** The plugin that contributed stopped or failed. */
    default void removed(T contribution) {
    }
}
