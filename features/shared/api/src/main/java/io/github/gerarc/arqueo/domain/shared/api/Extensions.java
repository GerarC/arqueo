package io.github.gerarc.arqueo.domain.shared.api;

import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;

import java.util.List;

/** Read access to extension points; the kernel provides it, so any plugin may need it. */
public interface Extensions {

    /** A list that always holds what is contributed to the point at the moment of reading. */
    <T> List<T> live(ExtensionPoint<T> point);
}
