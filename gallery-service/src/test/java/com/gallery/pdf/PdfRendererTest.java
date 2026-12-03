package com.gallery.pdf;

import com.gallery.exception.ReportGenerationException;
import freemarker.template.Configuration;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfRendererTest {

    private PdfRenderer renderer() {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_32);
        cfg.setClassForTemplateLoading(PdfRendererTest.class, "/templates");
        cfg.setDefaultEncoding("UTF-8");
        return new PdfRenderer(cfg);
    }

    @Test
    void ukrainianTextIsReadableInPdf() throws Exception {
        List<PhotoRow> rows = List.of(new PhotoRow(1, "Зима", "alice", "Публічне", "сніг", "03.12.2026 10:00"));
        byte[] pdf = renderer().render("pdf/album-card.ftlh",
                new AlbumCardData("Подорожі", "alice", "03.12.2026 10:05", rows, 1, 1, 0, 0));

        assertEquals("%PDF", new String(pdf, 0, 4));
        try (PDDocument document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Подорожі"));
            assertTrue(text.contains("Зима"));
        }
    }

    @Test
    void missingTemplateGivesErrorNotDocument() {
        assertThrows(ReportGenerationException.class, () -> renderer().render("pdf/none.ftlh", new Object()));
    }

    @Test
    void brokenDataGivesError() {
        assertThrows(ReportGenerationException.class, () -> renderer().render("pdf/album-card.ftlh", new Object()));
    }
}
