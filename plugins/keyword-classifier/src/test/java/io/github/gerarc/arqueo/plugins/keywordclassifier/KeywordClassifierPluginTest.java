package io.github.gerarc.arqueo.plugins.keywordclassifier;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;
import io.github.gerarc.arqueo.plugintestkit.FakePluginContext;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordClassifierPluginTest {

    private static DataRows answer(DataQuery query) {
        return query.entity().equals("category")
                ? new DataRows(List.of(Map.of("id", "cat-1")), false)
                : new DataRows(List.of(Map.of("id", "m-1"), Map.of("id", "m-2")), false);
    }

    private static FakePluginContext context() {
        return new FakePluginContext().withScopes("data:movement:read", "data:movement:write", "data:category:read")
                .withSetting("keyword", "coffee").withSetting("category", "Food").onQuery(KeywordClassifierPluginTest::answer);
    }

    @Test
    void afterAnImportItClassifiesTheMatchingMovementsInOneBatch() {
        FakePluginContext context = context();
        new KeywordClassifierPlugin().register(context);

        context.deliver(new ImportFinished(1, 0, 0, 0));

        assertThat(context.saves()).extracting(save -> save.id().orElseThrow()).containsExactly("m-1", "m-2");
        assertThat(context.saves()).allSatisfy(save -> assertThat(save.values()).containsEntry("categoryId", "cat-1"));
        assertThat(context.notices()).singleElement().satisfies(notice -> assertThat(notice).contains("2 movement"));
    }

    @Test
    void withoutAKeywordOrWithAnUnknownCategoryItChangesNothing() {
        FakePluginContext noKeyword = new FakePluginContext().withScopes("data:movement:write", "data:category:read");
        new KeywordClassifierPlugin().register(noKeyword);
        noKeyword.deliver(new ImportFinished(1, 0, 0, 0));
        assertThat(noKeyword.saves()).isEmpty();
        assertThat(noKeyword.notices()).isEmpty();

        FakePluginContext noCategory = new FakePluginContext().withScopes("data:movement:write", "data:category:read")
                .withSetting("keyword", "coffee").withSetting("category", "Nope")
                .onQuery(query -> new DataRows(List.of(), false));
        new KeywordClassifierPlugin().register(noCategory);
        noCategory.deliver(new ImportFinished(1, 0, 0, 0));
        assertThat(noCategory.saves()).isEmpty();
        assertThat(noCategory.notices()).singleElement().satisfies(notice -> assertThat(notice).startsWith("WARNING:"));
    }
}
