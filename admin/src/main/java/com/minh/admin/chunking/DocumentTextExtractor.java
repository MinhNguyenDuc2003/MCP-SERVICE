package com.minh.admin.chunking;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class DocumentTextExtractor {

    public String extract(InputStream input, String ext) throws IOException {
        return switch (ext.toLowerCase()) {
            case "pdf" -> extractPdf(input);
            case "docx" -> extractDocx(input);
            default -> extractPlainText(input);
        };
    }

    private String extractPdf(InputStream input) throws IOException {
        try (PDDocument doc = Loader.loadPDF(input.readAllBytes())) {
            return new PDFTextStripper().getText(doc);
        }
    }

    private String extractPlainText(InputStream input) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            char[] buf = new char[8192];
            StringBuilder sb = new StringBuilder();
            int n;
            while ((n = reader.read(buf)) != -1) sb.append(buf, 0, n);
            return sb.toString();
        }
    }

    private String extractDocx(InputStream input) {
        return "[DOCX text extraction not implemented]";
    }
}
