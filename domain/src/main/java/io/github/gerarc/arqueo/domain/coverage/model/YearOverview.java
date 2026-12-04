package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;

import java.util.List;

/**
 * Everything the year screen shows: the accounts with statements in the year plus the documents that
 * could not be imported (which have no period, so they are not tied to a year).
 *
 * @param year              the calendar year
 * @param accounts          one entry per account with a statement touching the year
 * @param rejectedDocuments failed and unsupported documents
 */
public record YearOverview(int year, List<AccountYear> accounts, List<DocumentOverview> rejectedDocuments) {

    public YearOverview {
        accounts = List.copyOf(accounts);
        rejectedDocuments = List.copyOf(rejectedDocuments);
    }
}
