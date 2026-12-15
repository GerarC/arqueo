package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.PrintResult;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.transform.Scale;
import javafx.stage.Window;

/**
 * Prints what a view shows, scaled to fit one page. The system print dialog is used, so a PDF printer
 * ("Microsoft Print to PDF" on Windows) gives a PDF. A scrolled view prints the part that is on screen.
 */
public final class ViewPrinter {

    private ViewPrinter() {
    }

    public static PrintResult print(Node content, Window owner) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            return PrintResult.NO_PRINTER;
        }
        if (!job.showPrintDialog(owner)) {
            return PrintResult.CANCELLED;
        }
        PageLayout page = job.getJobSettings().getPageLayout();
        double width = content.getLayoutBounds().getWidth();
        double height = content.getLayoutBounds().getHeight();
        double factor = width <= 0 || height <= 0 ? 1
                : Math.min(1, Math.min(page.getPrintableWidth() / width, page.getPrintableHeight() / height));
        Scale scale = new Scale(factor, factor);
        content.getTransforms().add(scale);
        try {
            if (job.printPage(content)) {
                job.endJob();
                return PrintResult.DONE;
            }
            job.cancelJob();
            return PrintResult.FAILED;
        } finally {
            content.getTransforms().remove(scale);
        }
    }
}
