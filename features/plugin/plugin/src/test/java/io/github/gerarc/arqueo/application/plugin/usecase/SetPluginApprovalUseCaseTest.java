package io.github.gerarc.arqueo.application.plugin.usecase;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginApprovalCommandPort;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginRuntimePort;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class SetPluginApprovalUseCaseTest {

    private static final String SHA = "a".repeat(64);

    private final List<String> calls = new ArrayList<>();

    private final PluginApprovalCommandPort approvals = new PluginApprovalCommandPort() {
        @Override
        public void approve(String sha256, String fileName) {
            calls.add("approve " + fileName);
        }

        @Override
        public void revoke(String sha256) {
            calls.add("revoke");
        }
    };

    private final PluginRuntimePort runtime = new PluginRuntimePort() {
        @Override
        public void activate(String sha256) {
            calls.add("activate");
        }

        @Override
        public void deactivate(String sha256) {
            calls.add("deactivate");
        }

        @Override
        public void rescan() {
            calls.add("rescan");
        }
    };

    private final SetPluginApprovalUseCase useCase = new SetPluginApprovalUseCase(
            () -> List.of(new PluginInfo("synthetic.jar", SHA, "Synthetic", "1.0", PluginStatus.PENDING_APPROVAL,
                    false, List.of(), List.of(), Optional.empty())),
            approvals, runtime);

    @Test
    void approvingWritesTheApprovalThenStartsThePlugin() {
        useCase.setPluginApproval(SHA, true);

        assertThat(calls).containsExactly("approve synthetic.jar", "activate");
    }

    @Test
    void revokingRemovesTheApprovalThenStopsThePlugin() {
        useCase.setPluginApproval(SHA, false);

        assertThat(calls).containsExactly("revoke", "deactivate");
    }
}
