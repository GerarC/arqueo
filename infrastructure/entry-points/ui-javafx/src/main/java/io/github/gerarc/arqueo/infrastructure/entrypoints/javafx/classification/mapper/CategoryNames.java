package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The categories known to the window and their display names. Predefined categories carry a translation key that is
 * resolved here through an explicit switch (so every key is visible to the bundle test); custom categories show the
 * name the user typed. The list is replaced as a whole, so readers on any thread see a consistent copy.
 */
public final class CategoryNames {

    private final Messages messages;
    private volatile Map<UUID, Category> byId = Map.of();
    private volatile List<Category> ordered = List.of();

    public CategoryNames(Messages messages) {
        this.messages = messages;
    }

    /** Replaces the known categories (keeps their order). */
    public void update(List<Category> categories) {
        Map<UUID, Category> copy = new HashMap<>();
        for (Category category : categories) {
            copy.put(category.id(), category);
        }
        byId = Map.copyOf(copy);
        ordered = List.copyOf(categories);
    }

    /** The name of the category, or empty when it is not known. */
    public Optional<String> find(UUID id) {
        Category category = byId.get(id);
        return category == null ? Optional.empty() : Optional.of(display(category));
    }

    /** The name of the category, or a neutral dash when there is none. */
    public String text(Optional<UUID> id) {
        return id.flatMap(this::find).orElseGet(() -> messages.get("classification.category.none"));
    }

    /** The display name of a category: translated for a predefined one, as typed for a custom one. */
    public String display(Category category) {
        return category.name().orElseGet(() -> translated(category.key().orElse("")));
    }

    private String translated(String key) {
        return switch (key) {
            case "salary" -> messages.get("category.salary");
            case "interest" -> messages.get("category.interest");
            case "transfers_in" -> messages.get("category.transfersIn");
            case "transfers_out" -> messages.get("category.transfersOut");
            case "groceries" -> messages.get("category.groceries");
            case "dining" -> messages.get("category.dining");
            case "transport" -> messages.get("category.transport");
            case "fuel" -> messages.get("category.fuel");
            case "parking" -> messages.get("category.parking");
            case "utilities" -> messages.get("category.utilities");
            case "telecom" -> messages.get("category.telecom");
            case "subscriptions" -> messages.get("category.subscriptions");
            case "shopping" -> messages.get("category.shopping");
            case "health" -> messages.get("category.health");
            case "education" -> messages.get("category.education");
            case "entertainment" -> messages.get("category.entertainment");
            case "taxes" -> messages.get("category.taxes");
            case "bank_fees" -> messages.get("category.bankFees");
            case "cash" -> messages.get("category.cash");
            case "savings_investment" -> messages.get("category.savingsInvestment");
            case "other" -> messages.get("category.other");
            default -> key;
        };
    }

    /** The categories in the order they were given. */
    public List<Category> all() {
        return ordered;
    }
}
