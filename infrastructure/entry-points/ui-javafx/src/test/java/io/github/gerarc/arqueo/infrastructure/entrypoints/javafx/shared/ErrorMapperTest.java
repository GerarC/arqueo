package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared;

import io.github.gerarc.arqueo.domain.account.exception.InvalidAliasException;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.constants.ErrorMapperConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorMapperTest {

    @Test
    void domainExceptionKeepsItsCodeAndParameters() {
        ErrorVm error = ErrorMapper.toErrorVm(new DomainException("synthetic.code", Map.of("max", "12")));

        assertThat(error).isEqualTo(new ErrorVm("synthetic.code", Map.of("max", "12")));
    }

    @Test
    void domainExceptionWrappedInAnotherFailureIsStillTranslatedByItsCode() {
        Throwable wrapped = new IllegalStateException("wrapper",
                InvalidAliasException.tooLong(30));

        ErrorVm error = ErrorMapper.toErrorVm(wrapped);

        assertThat(error.code()).isEqualTo("account.alias.tooLong");
        assertThat(error.params()).containsEntry("max", "30");
    }

    @Test
    void deeplyWrappedDomainExceptionIsFound() {
        Throwable deep = new RuntimeException(new IllegalStateException(
                new DomainException("synthetic.deep", Map.of())));

        assertThat(ErrorMapper.toErrorVm(deep).code()).isEqualTo("synthetic.deep");
    }

    @Test
    void plainFailureWithoutDomainCodeIsTheUnexpectedCodeWithNoParameters() {
        ErrorVm error = ErrorMapper.toErrorVm(new IllegalArgumentException("internal detail"));

        assertThat(error.code()).isEqualTo(ErrorMapperConstants.UNEXPECTED_CODE);
        assertThat(error.code()).isEqualTo("ui.unexpected");
        assertThat(error.params()).isEmpty();
    }

    @Test
    void internalMessageOfAnUnexpectedFailureIsNotShownAsAParameter() {
        ErrorVm error = ErrorMapper.toErrorVm(new IllegalStateException("secret-looking internal text"));

        assertThat(error.params()).doesNotContainKey("message");
        assertThat(error.params()).isEmpty();
    }

    @Test
    void failureWithAnEmptyCauseChainIsHandledWithoutLoopingForever() {
        ErrorVm error = ErrorMapper.toErrorVm(new RuntimeException("no cause"));

        assertThat(error.code()).isEqualTo(ErrorMapperConstants.UNEXPECTED_CODE);
    }
}
