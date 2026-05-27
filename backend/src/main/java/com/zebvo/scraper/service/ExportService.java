package com.zebvo.scraper.service;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.zebvo.scraper.dto.PostResponse;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ExportService {
    public byte[] toCsv(List<PostResponse> posts) {
        StringBuilder csv = new StringBuilder("id,platform,category,sentiment,country,language,engagement,createdAt,title,summary\n");
        for (PostResponse post : posts) {
            csv.append(post.id()).append(',')
                    .append(post.platform()).append(',')
                    .append(post.category()).append(',')
                    .append(post.sentiment()).append(',')
                    .append(escape(post.country())).append(',')
                    .append(escape(post.language())).append(',')
                    .append(post.engagementScore()).append(',')
                    .append(post.createdAt()).append(',')
                    .append(escape(post.title())).append(',')
                    .append(escape(post.summary())).append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] toPdf(List<PostResponse> posts) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, output);
        document.open();
        document.add(new Paragraph("Passport Social Media Posts"));
        document.add(new Paragraph(" "));
        for (PostResponse post : posts) {
            document.add(new Paragraph(post.title() + " [" + post.platform() + "]"));
            document.add(new Paragraph(post.summary()));
            document.add(new Paragraph("Category: " + post.category() + " | Sentiment: " + post.sentiment() + " | Engagement: " + post.engagementScore()));
            document.add(new Paragraph(" "));
        }
        document.close();
        return output.toByteArray();
    }

    private String escape(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }
}
