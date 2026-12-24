package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;

import java.util.List;

/** The state of every card, from its last statement of the period asked for. */
public interface GetCardReportServicePort {

    /** The snapshots of one currency, newest cut first. */
    List<CardSnapshot> getCardReport(SummaryQuery query);
}
