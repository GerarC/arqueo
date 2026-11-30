package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.model;

import java.util.Optional;
import java.util.UUID;

/** One entry of the choice box: the text shown and the account it stands for (empty for "None"). */
public record Choice(String text, Optional<UUID> accountId) {

    @Override
    public String toString() {
        return text;
    }
}
