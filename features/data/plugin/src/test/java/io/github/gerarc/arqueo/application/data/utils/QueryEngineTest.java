package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.Aggregate;
import io.github.gerarc.arqueo.domain.data.model.AggregateFunction;
import io.github.gerarc.arqueo.domain.data.model.CompareOperator;
import io.github.gerarc.arqueo.domain.data.model.DateBucket;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityRows;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.data.model.FilterAll;
import io.github.gerarc.arqueo.domain.data.model.FilterCompare;
import io.github.gerarc.arqueo.domain.data.model.FilterNot;
import io.github.gerarc.arqueo.domain.data.model.GroupKey;
import io.github.gerarc.arqueo.domain.data.model.SortKey;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The engine against a small synthetic entity: invented amounts, two currencies. */
class QueryEngineTest {

    private static final EntityDescriptor ENTITY = new EntityDescriptor("sample", List.of(
            FieldDescriptor.of("date", FieldType.DATE),
            FieldDescriptor.amount("amount", "currency"),
            FieldDescriptor.of("currency", FieldType.TEXT),
            FieldDescriptor.of("note", FieldType.TEXT)));

    private static final List<Map<String, Object>> ROWS = List.of(
            row("2025-01-10", "10.00", "COP", "Coffee shop"),
            row("2025-01-20", "-4.50", "COP", "Bus"),
            row("2025-02-03", "7.25", "USD", "Refund"),
            row("2025-02-05", "3.00", "COP", "coffee beans"));

    private static Map<String, Object> row(String date, String amount, String currency, String note) {
        return Map.of("date", LocalDate.parse(date), "amount", new BigDecimal(amount), "currency", currency,
                "note", note);
    }

    private static EntityQuery query(Optional<io.github.gerarc.arqueo.domain.data.model.DataFilter> filter,
            List<GroupKey> groupBy, List<Aggregate> aggregates, List<SortKey> sort, int limit) {
        return new EntityQuery("sample", filter, List.of(), groupBy, aggregates, sort, limit, 0);
    }

    @Test
    void filtersCombineAndTextComparisonsIgnoreCase() {
        var filter = new FilterAll(List.of(
                new FilterCompare("note", CompareOperator.CONTAINS, "COFFEE"),
                new FilterNot(new FilterCompare("amount", CompareOperator.LT, "5"))));

        EntityRows rows = QueryEngine.run(ENTITY, ROWS, query(Optional.of(filter), List.of(), List.of(), List.of(), 0));

        assertThat(rows.rows()).extracting(row -> row.get("note")).containsExactly("Coffee shop");
    }

    @Test
    void amountsAreNeverAddedAcrossCurrencies() {
        var sum = new Aggregate(AggregateFunction.SUM, Optional.of("amount"), "total");

        EntityRows rows = QueryEngine.run(ENTITY, ROWS,
                query(Optional.empty(), List.of(), List.of(sum), List.of(new SortKey("currency", false)), 0));

        assertThat(rows.rows()).hasSize(2);
        assertThat(rows.rows().get(0)).containsEntry("currency", "COP").containsEntry("total", new BigDecimal("8.50"));
        assertThat(rows.rows().get(1)).containsEntry("currency", "USD").containsEntry("total", new BigDecimal("7.25"));
    }

    @Test
    void groupsByMonthAndCountsRows() {
        var count = new Aggregate(AggregateFunction.COUNT, Optional.empty(), "n");

        EntityRows rows = QueryEngine.run(ENTITY, ROWS, query(Optional.empty(),
                List.of(new GroupKey("date", DateBucket.MONTH)), List.of(count),
                List.of(new SortKey("date", true)), 0));

        assertThat(rows.rows()).extracting(row -> row.get("date"))
                .containsExactly(LocalDate.parse("2025-02-01"), LocalDate.parse("2025-01-01"));
        assertThat(rows.rows()).extracting(row -> row.get("n")).containsExactly(2L, 2L);
    }

    @Test
    void sortsAndPagesAndSaysWhenTruncated() {
        EntityRows rows = QueryEngine.run(ENTITY, ROWS,
                query(Optional.empty(), List.of(), List.of(), List.of(new SortKey("amount", true)), 2));

        assertThat(rows.rows()).extracting(row -> row.get("note")).containsExactly("Coffee shop", "Refund");
        assertThat(rows.truncated()).isTrue();
    }

    @Test
    void anUnknownFieldOrAWrongValueIsRefusedWithACode() {
        assertThatThrownBy(() -> QueryEngine.run(ENTITY, ROWS, query(
                Optional.of(new FilterCompare("missing", CompareOperator.EQ, "x")), List.of(), List.of(), List.of(), 0)))
                .isInstanceOfSatisfying(DataQueryException.class, e -> assertThat(e.code()).isEqualTo("data.unknownField"));
        assertThatThrownBy(() -> QueryEngine.run(ENTITY, ROWS, query(
                Optional.of(new FilterCompare("amount", CompareOperator.GT, "not a number")), List.of(), List.of(), List.of(), 0)))
                .isInstanceOfSatisfying(DataQueryException.class, e -> assertThat(e.code()).isEqualTo("data.badValue"));
        assertThatThrownBy(() -> QueryEngine.run(ENTITY, ROWS, query(Optional.empty(), List.of(),
                List.of(new Aggregate(AggregateFunction.SUM, Optional.of("note"), "x")), List.of(), 0)))
                .isInstanceOfSatisfying(DataQueryException.class, e -> assertThat(e.code()).isEqualTo("data.badAggregate"));
    }

    @Test
    void aQueryThatRunsPastItsDeadlineStopsWithATimeout() {
        List<Map<String, Object>> many = java.util.stream.IntStream.range(0, 1000)
                .mapToObj(i -> row("2025-01-10", "1.00", "COP", "note " + i)).toList();
        java.util.concurrent.atomic.AtomicLong now = new java.util.concurrent.atomic.AtomicLong();
        QueryDeadline deadline = QueryDeadline.after(java.time.Duration.ofSeconds(2), now::get);
        now.set(java.time.Duration.ofSeconds(3).toNanos());

        assertThatThrownBy(() -> QueryEngine.run(ENTITY, many,
                query(Optional.empty(), List.of(), List.of(), List.of(), 0), deadline))
                .isInstanceOf(io.github.gerarc.arqueo.domain.data.exception.DataQueryException.class)
                .extracting(e -> ((io.github.gerarc.arqueo.domain.data.exception.DataQueryException) e).code())
                .isEqualTo("data.timeout");
        // Within its time the same query answers.
        assertThat(QueryEngine.run(ENTITY, many, query(Optional.empty(), List.of(), List.of(), List.of(), 0),
                QueryDeadline.after(java.time.Duration.ofSeconds(2), () -> 0L)).rows()).hasSize(1000);
    }
}
