package io.github.gerarc.arqueo.pluginapi.domain.event.model;

/**
 * Something that happened in Arqueo that a plugin can be told about. Every event type is a record of the contract
 * that names, with {@link io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission}, the permission a
 * plugin must declare to subscribe to it. Events carry facts, never file names, paths or statement content.
 */
public interface ArqueoEvent {
}
