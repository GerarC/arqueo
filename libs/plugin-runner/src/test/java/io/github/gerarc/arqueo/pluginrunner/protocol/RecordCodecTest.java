package io.github.gerarc.arqueo.pluginrunner.protocol;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.AllFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.QueryFilter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecordCodecTest {

    private static <T> T roundTrip(Object value, Class<T> type) {
        return RecordCodec.decode(Json.parse(Json.write(RecordCodec.encode(value))), type);
    }

    @Test
    void aQueryWithANestedSealedFilterSurvivesTheTripThroughJson() {
        QueryFilter filter = new AllFilter(List.of(new CompareFilter("amount", Operator.GT, new BigDecimal("1.50")),
                new CompareFilter("date", Operator.GE, LocalDate.of(2026, 1, 1)),
                new CompareFilter("currency", Operator.EQ, "COP"), new CompareFilter("n", Operator.LT, 7L)));
        DataQuery query = new DataQuery("movement", Optional.of(filter), List.of("amount"), List.of(), List.of(),
                List.of(), 10, 0);

        assertThat(roundTrip(query, DataQuery.class)).isEqualTo(query);
    }

    @Test
    void rowsKeepTheTypesOfTheirCells() {
        DataRows rows = new DataRows(List.of(Map.of("amount", new BigDecimal("12.50"), "date", LocalDate.of(2026, 1, 5),
                "n", 3L, "ok", true, "name", "Shop")), false);

        assertThat(roundTrip(rows, DataRows.class)).isEqualTo(rows);
    }

    @Test
    void aTypeNameThatIsNotAPermittedSubclassIsRefused() {
        Object tree = Json.parse("{\"@type\":\"java.lang.ProcessBuilder\",\"field\":\"x\"}");

        assertThatThrownBy(() -> RecordCodec.decode(tree, QueryFilter.class))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aValueOfTheWrongShapeIsRefusedInsteadOfCreatingAnything() {
        Object tree = Json.parse("{\"entity\":{\"x\":1}}");

        assertThatThrownBy(() -> RecordCodec.decode(tree, DataQuery.class)).isInstanceOf(RuntimeException.class);
    }

    @Test
    void jsonKeepsQuotesNewlinesAndUnicodeInOneLine() {
        String text = "a \"quoted\"\nline\té \\ end";

        String written = Json.write(Map.of("k", text));

        assertThat(written).doesNotContain("\n");
        assertThat(((Map<?, ?>) Json.parse(written)).get("k")).isEqualTo(text);
    }
}
