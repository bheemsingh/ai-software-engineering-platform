package com.ai.engineering.platform.knowledge;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.tika.Tika;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Locale;

@ApplicationScoped
public class DocumentTextExtractor {
    private final Tika tika = new Tika();

    public ExtractedDocument extract(UploadKnowledgeRequest request) {
        String name = request.fileName();
        String lower = name.toLowerCase(Locale.ROOT);
        String type;
        if (lower.endsWith(".pdf")) type = "PDF";
        else if (lower.endsWith(".docx")) type = "DOCX";
        else if (lower.endsWith(".txt")) type = "TXT";
        else if (lower.endsWith(".md") || lower.endsWith(".markdown")) type = "MARKDOWN";
        else throw new IllegalArgumentException("Supported file types: PDF, DOCX, TXT and Markdown");

        try {
            byte[] bytes = Base64.getDecoder().decode(request.contentBase64());
            if (bytes.length == 0 || bytes.length > 10 * 1024 * 1024)
                throw new IllegalArgumentException("Decoded file must be between 1 byte and 10 MB");
            String text = tika.parseToString(new ByteArrayInputStream(bytes));
            if (text == null || text.isBlank())
                throw new IllegalArgumentException("No extractable text found in document");
            return new ExtractedDocument(name, type, text);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to extract text from uploaded document", e);
        }
    }

    public record ExtractedDocument(String fileName, String sourceType, String text) {}
}
