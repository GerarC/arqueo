package io.github.gerarc.arqueo.domain.data.model;

/** A condition on the rows of an entity: a comparison, or a combination of conditions. */
public sealed interface DataFilter permits FilterCompare, FilterAll, FilterAny, FilterNot {
}
