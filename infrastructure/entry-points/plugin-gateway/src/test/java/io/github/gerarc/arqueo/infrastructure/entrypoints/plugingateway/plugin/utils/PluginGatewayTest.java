package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.plugin.utils;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class PluginGatewayTest {

    @Test
    void theGatewayServesEveryPortOfTheContractThatAPluginCanAskFor() {
        Set<Class<?>> contractPorts = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.gerarc.arqueo.pluginapi").stream()
                .filter(type -> type.isInterface() && type.isAnnotatedWith(RequiresPermission.class))
                .map(JavaClass::reflect)
                .collect(Collectors.toSet());
        PluginGateway gateway = new PluginGateway(query -> null, () -> null, year -> null, query -> null);

        Set<Class<?>> served = gateway.ports().stream()
                .flatMap(port -> Arrays.stream(port.getClass().getInterfaces()))
                .filter(type -> type.isAnnotationPresent(RequiresPermission.class))
                .collect(Collectors.toSet());

        assertThat(contractPorts).isNotEmpty();
        assertThat(served).isEqualTo(contractPorts);
    }
}
