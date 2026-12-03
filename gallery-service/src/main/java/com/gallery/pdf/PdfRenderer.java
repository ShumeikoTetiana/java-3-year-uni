package com.gallery.pdf;

import com.gallery.exception.ReportGenerationException;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.io.StringWriter;
import java.util.Map;

@Component
public class PdfRenderer {
    static final String REGULAR_FONT = "fonts/DejaVuSans.ttf";
    static final String BOLD_FONT = "fonts/DejaVuSans-Bold.ttf";
    static final String FONT_FAMILY = "DejaVu Sans";

    private final Configuration freemarker;

    public PdfRenderer(Configuration freemarker) {
        this.freemarker = freemarker;
        for (String font : new String[]{REGULAR_FONT, BOLD_FONT}) {
            if (!new ClassPathResource(font).exists()) {
                throw new IllegalStateException("PDF font not found on classpath: " + font);
            }
        }
    }

    public byte[] render(String template, Object data) {
        try {
            StringWriter html = new StringWriter();
            freemarker.getTemplate(template).process(Map.of("doc", data), html);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.useFont(() -> open(REGULAR_FONT), FONT_FAMILY, 400,
                    BaseRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(() -> open(BOLD_FONT), FONT_FAMILY, 700,
                    BaseRendererBuilder.FontStyle.NORMAL, true);
            builder.withHtmlContent(html.toString(), null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ReportGenerationException("Cannot render " + template, e);
        }
    }

    private static InputStream open(String path) {
        try {
            return new ClassPathResource(path).getInputStream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
