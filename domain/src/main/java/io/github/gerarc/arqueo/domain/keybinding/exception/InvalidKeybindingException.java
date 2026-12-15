package io.github.gerarc.arqueo.domain.keybinding.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/**
 * A shortcut or a keybinding change that cannot be accepted. The code is {@code keybinding.<reason>} and the
 * {@code reason} parameter repeats it:
 * {@code malformed}, {@code needsModifier}, {@code unknownAction} or {@code conflictsWith} (then {@code with} is the id
 * of the action that already uses it).
 */
public class InvalidKeybindingException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidKeybindingException(String reason) {
        super("keybinding." + reason, Map.of("reason", reason));
    }

    public InvalidKeybindingException(String reason, String with) {
        super("keybinding." + reason, Map.of("reason", reason, "with", with));
    }
}
