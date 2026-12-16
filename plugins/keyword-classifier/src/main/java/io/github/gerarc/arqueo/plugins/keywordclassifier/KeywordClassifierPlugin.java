package io.github.gerarc.arqueo.plugins.keywordclassifier;

import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveAllDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AllFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveAllRequest;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.NoticeLevel;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingField;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingType;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingsContribution;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.gerarc.arqueo.plugins.keywordclassifier.KeywordClassifierConstants.NEEDS_CONFIRMATION;
import static io.github.gerarc.arqueo.plugins.keywordclassifier.KeywordClassifierConstants.SETTING_CATEGORY;
import static io.github.gerarc.arqueo.plugins.keywordclassifier.KeywordClassifierConstants.SETTING_KEYWORD;

/**
 * After every import, gives the category the user named to the uncategorised movements whose description contains the
 * keyword the user typed. It shows how a plugin writes safely:
 * <ul>
 *   <li>one {@code saveAll} batch: it applies completely or not at all, and Settings lists it as one change that can be
 *       undone as one;</li>
 *   <li>the classification has the origin PLUGIN, so it never overwrites what the user chose by hand and the rules do
 *       not overwrite it;</li>
 *   <li>a batch bigger than the limit the user set waits for the user's answer ({@code data.needsConfirmation}); the
 *       plugin is only told that it is waiting.</li>
 * </ul>
 * The category must exist already (the user creates it). Reading descriptions needs the sensitive scope
 * {@code data:movement.description:read}, which the user sees when approving the plugin.
 */
public final class KeywordClassifierPlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new SettingsContribution("keywordclassifier.settings", "Keyword classifier", List.of(
                new SettingField(SETTING_KEYWORD, "Description contains", SettingType.TEXT, "", List.of()),
                new SettingField(SETTING_CATEGORY, "Give this category (name of an existing one)", SettingType.TEXT, "",
                        List.of()))));
        QueryDataServicePort query = context.port(QueryDataServicePort.class);
        SaveAllDataServicePort save = context.port(SaveAllDataServicePort.class);
        context.contribute(new EventSubscription<>("keywordclassifier.import", ImportFinished.class,
                event -> classify(context, query, save)));
    }

    private static void classify(PluginContext context, QueryDataServicePort query, SaveAllDataServicePort save) {
        String keyword = context.settings().get(SETTING_KEYWORD).orElse("").strip();
        String category = context.settings().get(SETTING_CATEGORY).orElse("").strip();
        if (keyword.isEmpty() || category.isEmpty()) {
            return;
        }
        DataRows categories = query.query(new DataQuery("category",
                Optional.of(new CompareFilter("name", Operator.EQ, category)), List.of("id"), List.of(), List.of(),
                List.of(), 1, 0));
        if (categories.rows().isEmpty()) {
            context.notify("Keyword classifier: there is no category called " + category, NoticeLevel.WARNING);
            return;
        }
        String categoryId = String.valueOf(categories.rows().get(0).get("id"));
        DataRows movements = query.query(new DataQuery("movement", Optional.of(new AllFilter(List.of(
                new CompareFilter("categoryId", Operator.IS_NULL, Boolean.TRUE),
                new CompareFilter("description", Operator.CONTAINS, keyword)))),
                List.of("id"), List.of(), List.of(), List.of(), 0, 0));
        if (movements.rows().isEmpty()) {
            return;
        }
        List<SaveRequest> saves = movements.rows().stream()
                .map(row -> SaveRequest.of("movement", String.valueOf(row.get("id")), Map.of("categoryId", categoryId)))
                .toList();
        try {
            save.saveAll(new SaveAllRequest(saves, List.of()));
            context.notify("Keyword classifier: " + saves.size() + " movement(s) classified as " + category,
                    NoticeLevel.INFO);
        } catch (DataQueryFailedException e) {
            if (!NEEDS_CONFIRMATION.equals(e.code())) {
                throw e;
            }
            context.notify("Keyword classifier: " + saves.size() + " changes wait for your answer in Settings",
                    NoticeLevel.INFO);
        }
    }
}
