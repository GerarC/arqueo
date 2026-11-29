package io.github.gerarc.arqueo.domain.tax.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Something the user should look at before trusting a figure. The UI translates the code. */
public record TaxWarning(String code, Map<String, String> params) {

    public TaxWarning {
        Objects.requireNonNull(code, "code");
        params = Map.copyOf(params);
    }

    /** A warning with parameters given as key, value, key, value... */
    public static TaxWarning of(String code, String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new TaxWarning(code, map);
    }
}
