package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.CardVm;

import java.util.List;

public interface CardsView {

    void showLoading();

    void showNoCurrency();

    void showError(ErrorVm error);

    void showCards(List<CardVm> cards);
}
