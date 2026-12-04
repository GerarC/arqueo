package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Pure rule: the environment, the operating system name and the home folder are all passed in. */
class AppDataDirectoryTest {

    private static final Path HOME = Path.of("synthetic-home");
    private static final String LOCAL_APP_DATA = Path.of("synthetic-local-app-data").toString();
    private static final String XDG = Path.of("synthetic-xdg-data").toString();

    @Test
    void windowsUsesLocalAppDataWhenItIsSet() {
        Path file = AppDataDirectory.defaultDatabaseFile(
                Map.of("LOCALAPPDATA", LOCAL_APP_DATA), "Windows 11", HOME);

        assertThat(file).isEqualTo(Path.of(LOCAL_APP_DATA, "Arqueo", "arqueo.db"));
    }

    @Test
    void windowsFallsBackToTheHomeFolderWhenLocalAppDataIsMissing() {
        Path file = AppDataDirectory.defaultDatabaseFile(Map.of(), "Windows 10", HOME);

        assertThat(file).isEqualTo(HOME.resolve("AppData").resolve("Local").resolve("Arqueo").resolve("arqueo.db"));
    }

    @Test
    void windowsTreatsBlankLocalAppDataAsUnset() {
        Path file = AppDataDirectory.defaultDatabaseFile(
                Map.of("LOCALAPPDATA", "   "), "Windows 11", HOME);

        assertThat(file).isEqualTo(HOME.resolve("AppData").resolve("Local").resolve("Arqueo").resolve("arqueo.db"));
    }

    @Test
    void macOsUsesApplicationSupportEvenWhenLocalAppDataIsSet() {
        Path file = AppDataDirectory.defaultDatabaseFile(
                Map.of("LOCALAPPDATA", LOCAL_APP_DATA), "Mac OS X", HOME);

        assertThat(file).isEqualTo(HOME.resolve("Library").resolve("Application Support")
                .resolve("Arqueo").resolve("arqueo.db"));
    }

    @Test
    void darwinIsTreatedAsMacOsAndNotAsWindows() {
        // "darwin" contains "win": the macOS rule must be checked first.
        Path file = AppDataDirectory.defaultDatabaseFile(
                Map.of("LOCALAPPDATA", LOCAL_APP_DATA), "Darwin", HOME);

        assertThat(file).isEqualTo(HOME.resolve("Library").resolve("Application Support")
                .resolve("Arqueo").resolve("arqueo.db"));
        assertThat(file.toString()).doesNotContain(LOCAL_APP_DATA);
    }

    @Test
    void linuxUsesXdgDataHomeWhenItIsSet() {
        Path file = AppDataDirectory.defaultDatabaseFile(Map.of("XDG_DATA_HOME", XDG), "Linux", HOME);

        assertThat(file).isEqualTo(Path.of(XDG, "arqueo", "arqueo.db"));
    }

    @Test
    void linuxFallsBackToTheLocalShareFolderWhenXdgIsMissing() {
        Path file = AppDataDirectory.defaultDatabaseFile(Map.of(), "Linux", HOME);

        assertThat(file).isEqualTo(HOME.resolve(".local").resolve("share").resolve("arqueo").resolve("arqueo.db"));
    }

    @Test
    void linuxTreatsBlankXdgDataHomeAsUnset() {
        Path file = AppDataDirectory.defaultDatabaseFile(Map.of("XDG_DATA_HOME", ""), "Linux", HOME);

        assertThat(file).isEqualTo(HOME.resolve(".local").resolve("share").resolve("arqueo").resolve("arqueo.db"));
    }

    @Test
    void linuxIgnoresLocalAppDataBecauseItIsAWindowsVariable() {
        Path file = AppDataDirectory.defaultDatabaseFile(
                Map.of("LOCALAPPDATA", LOCAL_APP_DATA), "Linux", HOME);

        assertThat(file).isEqualTo(HOME.resolve(".local").resolve("share").resolve("arqueo").resolve("arqueo.db"));
    }

    @Test
    void operatingSystemNameIsMatchedIgnoringCase() {
        Map<String, String> env = Map.of("LOCALAPPDATA", LOCAL_APP_DATA);

        assertThat(AppDataDirectory.defaultDatabaseFile(env, "WINDOWS 11", HOME))
                .isEqualTo(Path.of(LOCAL_APP_DATA, "Arqueo", "arqueo.db"));
        assertThat(AppDataDirectory.defaultDatabaseFile(env, "MAC OS X", HOME))
                .isEqualTo(HOME.resolve("Library").resolve("Application Support").resolve("Arqueo").resolve("arqueo.db"));
        assertThat(AppDataDirectory.defaultDatabaseFile(env, "DARWIN", HOME))
                .isEqualTo(HOME.resolve("Library").resolve("Application Support").resolve("Arqueo").resolve("arqueo.db"));
    }

    @Test
    void unknownOperatingSystemUsesTheLinuxRule() {
        assertThat(AppDataDirectory.defaultDatabaseFile(Map.of(), "FreeBSD", HOME))
                .isEqualTo(HOME.resolve(".local").resolve("share").resolve("arqueo").resolve("arqueo.db"));
        assertThat(AppDataDirectory.defaultDatabaseFile(Map.of(), null, HOME))
                .isEqualTo(HOME.resolve(".local").resolve("share").resolve("arqueo").resolve("arqueo.db"));
    }

    @Test
    void windowsKeepsLogsInALogsFolderOfTheApplicationFolder() {
        assertThat(AppDataDirectory.defaultLogDirectory(Map.of("LOCALAPPDATA", LOCAL_APP_DATA), "Windows 11", HOME))
                .isEqualTo(Path.of(LOCAL_APP_DATA, "Arqueo", "logs"));
        assertThat(AppDataDirectory.defaultLogDirectory(Map.of(), "Windows 10", HOME))
                .isEqualTo(HOME.resolve("AppData").resolve("Local").resolve("Arqueo").resolve("logs"));
    }

    @Test
    void macOsKeepsLogsInLibraryLogs() {
        assertThat(AppDataDirectory.defaultLogDirectory(Map.of("LOCALAPPDATA", LOCAL_APP_DATA), "Darwin", HOME))
                .isEqualTo(HOME.resolve("Library").resolve("Logs").resolve("Arqueo"));
    }

    @Test
    void linuxKeepsLogsInTheXdgStateHomeOrItsDefault() {
        assertThat(AppDataDirectory.defaultLogDirectory(Map.of("XDG_STATE_HOME", XDG), "Linux", HOME))
                .isEqualTo(Path.of(XDG, "arqueo"));
        assertThat(AppDataDirectory.defaultLogDirectory(Map.of(), "Linux", HOME))
                .isEqualTo(HOME.resolve(".local").resolve("state").resolve("arqueo"));
    }
}
