package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Month names of the Nu statements: abbreviations of the movements list and full names of the total debt line.
 * Spanish, case, accents and punctuation ignored.
 */
class NuMonthsTest {

    @ParameterizedTest
    @CsvSource({
            "ene,1", "feb,2", "mar,3", "abr,4", "may,5", "jun,6",
            "jul,7", "ago,8", "sep,9", "sept,9", "oct,10", "nov,11", "dic,12"
    })
    void mapsEveryAbbreviationToItsMonthNumber(String abbreviation, int month) {
        assertThat(NuMonths.parse(abbreviation)).hasValue(month);
    }

    @ParameterizedTest
    @ValueSource(strings = {"OCT", "Oct.", "oct", "Oct", "DIC.", "ÉNE", "Sép"})
    void ignoresCaseAccentsAndATrailingDot(String written) {
        assertThat(NuMonths.parse(written)).isPresent();
    }

    @Test
    void sameAbbreviationWrittenInDifferentWaysGivesTheSameMonth() {
        assertThat(NuMonths.parse("OCT")).isEqualTo(NuMonths.parse("Oct.")).isEqualTo(NuMonths.parse("oct"));
        assertThat(NuMonths.parse("Oct.")).hasValue(10);
        assertThat(NuMonths.parse("ÉNE")).hasValue(1);
        assertThat(NuMonths.parse("Sép")).hasValue(9);
    }

    @ParameterizedTest
    @ValueSource(strings = {"xyz", "", "octubre", "   "})
    void rejectsUnknownSpellingsInsteadOfGuessingThem(String written) {
        assertThat(NuMonths.parse(written)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "ENERO,1", "FEBRERO,2", "MARZO,3", "ABRIL,4", "MAYO,5", "JUNIO,6",
            "JULIO,7", "AGOSTO,8", "SEPTIEMBRE,9", "OCTUBRE,10", "NOVIEMBRE,11", "DICIEMBRE,12"
    })
    void mapsEveryFullMonthNameToItsMonthNumber(String name, int month) {
        assertThat(NuMonths.parseFullName(name)).hasValue(month);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Octubre", "octubre", "OCTUBRE.", "SEPTIEMBRE"})
    void fullMonthNamesIgnoreCaseAccentsAndPunctuation(String written) {
        assertThat(NuMonths.parseFullName(written)).isPresent();
    }

    @ParameterizedTest
    @ValueSource(strings = {"OCT", "oct", "xyz", "", "SEPT", "   "})
    void fullMonthNameParsingRejectsAbbreviationsAndUnknownText(String written) {
        assertThat(NuMonths.parseFullName(written)).isEmpty();
    }
}
