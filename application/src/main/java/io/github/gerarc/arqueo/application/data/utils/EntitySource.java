package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;

import java.util.List;
import java.util.Map;

/**
 * Where the rows of one entity of the catalog come from: the read ports of the application. A row holds a value per
 * field (text, whole number, decimal, date or boolean) and leaves out the fields it has no value for.
 */
public interface EntitySource {

    EntityDescriptor descriptor();

    List<Map<String, Object>> rows();
}
