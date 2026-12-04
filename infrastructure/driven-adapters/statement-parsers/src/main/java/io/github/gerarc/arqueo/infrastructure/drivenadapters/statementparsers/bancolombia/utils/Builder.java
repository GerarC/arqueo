package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Page;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

// ---------------------------------------------------------------- sections

public final class Builder {
    public final Currency currency;
    public final Page summary;
    public final List<Page> details = new ArrayList<>();

    public Builder(Currency currency, Page summary) {
        this.currency = currency;
        this.summary = summary;
    }
}
