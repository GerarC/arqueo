package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.constants.ErrorMapperConstants.UNEXPECTED_CODE;

/** Turns whatever a use case threw into an {@link ErrorVm}; domain errors keep their own code and parameters. */
public final class ErrorMapper {

    private ErrorMapper() {
    }

    public static ErrorVm toErrorVm(Throwable error) {
        Throwable cause = error;
        while (!(cause instanceof DomainException) && cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        if (cause instanceof DomainException domain) {
            return new ErrorVm(domain.code(), domain.params());
        }
        return new ErrorVm(UNEXPECTED_CODE, Map.of());
    }
}
