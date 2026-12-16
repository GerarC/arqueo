package io.github.gerarc.arqueo.domain.plugin.api;

/** Tells the plugins that the user opened a view. */
public interface NotifyViewOpenedServicePort {

    void notifyViewOpened(String viewId);
}
