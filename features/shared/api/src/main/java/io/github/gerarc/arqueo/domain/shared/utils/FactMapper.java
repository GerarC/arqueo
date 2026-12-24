package io.github.gerarc.arqueo.domain.shared.utils;

import java.util.LinkedHashMap;

import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Translates what a parser read into facts, using the parser's dictionary. It knows no institution. A figure the
 * statement does not print gives no fact.
 */
public final class FactMapper {

    private FactMapper() {
    }

    /**
     * @param printed    what the parser read, by its own key (a label or a figure name)
     * @param dictionary how each key translates, in the order the facts are returned
     * @param unmapped   keys the parser reads only for its own checks
     * @throws IllegalStateException when a key is in neither: nothing is guessed
     */
    public static <K> List<Fact> map(Map<K, SourcedMoney> printed, Map<K, FactMapping> dictionary, Set<K> unmapped) {
        printed.keySet().forEach(key -> {
            if (!dictionary.containsKey(key) && !unmapped.contains(key)) {
                throw new IllegalStateException("No translation declared for the figure " + key);
            }
        });
        List<Fact> facts = new ArrayList<>();
        dictionary.forEach((key, mapping) -> {
            SourcedMoney value = printed.get(key);
            if (value != null) {
                SourcedMoney signed = mapping.sign() == FactSign.NEGATED
                        ? new SourcedMoney(value.money().negate(), value.source()) : value;
                facts.add(new Fact(mapping.kind(), mapping.detail(), signed));
            }
        });
        return Fact.ordered(facts);
    }

    /**
     * The figures that have no common name: they keep their own, for reconciliation and audit.
     */
    public static <K> Map<K, SourcedMoney> untranslated(
            Map<K, SourcedMoney> printed, Map<K, FactMapping> dictionary) {
        Map<K, SourcedMoney> rest = new LinkedHashMap<>(printed);
        rest.keySet().removeAll(dictionary.keySet());
        return rest;
    }
}
