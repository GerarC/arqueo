package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;

/** Constants of the form 220 entry: the bundle key of each figure and the entry block it feeds, in the same order. */
public final class TaxCertificatesConstants {

    private TaxCertificatesConstants() {
    }

    public static final String[] FORM_220_LABEL_KEYS = {"tax.form220.gross", "tax.form220.health",
            "tax.form220.pension", "tax.form220.voluntary", "tax.form220.withholding"};

    public static final TaxEntryBlock[] FORM_220_BLOCKS = {TaxEntryBlock.LABOR_INCOME, TaxEntryBlock.MANDATORY_HEALTH,
            TaxEntryBlock.MANDATORY_PENSION, TaxEntryBlock.VOLUNTARY_PENSION_AFC, TaxEntryBlock.LABOR_WITHHOLDING};

    public static final double HELP_WIDTH = 440;
}
