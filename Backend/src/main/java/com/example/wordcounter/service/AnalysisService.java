package com.example.wordcounter.service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.BreakIterator;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.wordcounter.model.AnalysisResponse;

@Service
public class AnalysisService {

    /**
     * Try to read .txt directly; for other file types attempt to extract text via Apache Tika.
     */
    public AnalysisResponse analyzeFile(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }

        String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        String textContent;

        try {
            if (fileName.endsWith(".txt") || contentType.startsWith("text")) {
                // Read plain text file as UTF-8
                textContent = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))
                        .lines()
                        .collect(Collectors.joining("\n"));
            } else {
                // Use Apache Tika for other file types (docx, pdf, etc.)
                AutoDetectParser parser = new AutoDetectParser();
                BodyContentHandler handler = new BodyContentHandler(-1); // -1 allows unlimited
                Metadata metadata = new Metadata();
                try (InputStream stream = file.getInputStream()) {
                    parser.parse(stream, handler, metadata);
                    textContent = handler.toString();
                }
            }
        } catch (Exception e) {
            // Re-throw so controller can log and return an error response
            throw new Exception("Failed to extract text from uploaded file: " + e.getMessage(), e);
        }

        return analyze(textContent);
    }

    public AnalysisResponse analyze(String text) {
        if (text == null) {
            return AnalysisResponse.createErrorResponse();
        }

        long characterCount = text.length();
        String trimmedText = text.trim();

        long wordCount = trimmedText.isEmpty() ? 0 : trimmedText.split("\\s+").length;
        long sentenceCount = countSentences(trimmedText);
        long paragraphCount = countParagraphs(trimmedText);

        return new AnalysisResponse(wordCount, characterCount, sentenceCount, paragraphCount);
    }

    /**
     * Use BreakIterator to count sentences — far more robust than a simple regex split.
     */
    private long countSentences(String text) {
        if (text == null || text.isEmpty()) return 0;

        BreakIterator iterator = BreakIterator.getSentenceInstance(Locale.ENGLISH);
        iterator.setText(text);
        int start = iterator.first();
        int end = iterator.next();

        long count = 0;
        while (end != BreakIterator.DONE) {
            String sentence = text.substring(start, end).trim();
            if (!sentence.isEmpty()) count++;
            start = end;
            end = iterator.next();
        }
        return count;
    }

    /**
     * Count paragraphs as blocks separated by one or more blank lines (recommended),
     * and fall back to counting non-empty lines if the blank-line split yields only one block
     * but the text contains many single newlines (common with pasted text).
     */
    private long countParagraphs(String text) {
        if (text == null || text.isEmpty()) return 0;

        // Split on one or more blank lines (windows/unix)
        String[] blocks = text.split("\\r?\\n\\s*\\r?\\n+");
        long nonEmptyBlocks = Arrays.stream(blocks)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .count();

        if (nonEmptyBlocks > 0) {
            return nonEmptyBlocks;
        }

        // fallback: count non-empty lines (if user uses single newlines between paragraphs)
        long nonEmptyLines = Arrays.stream(text.split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .count();

        // If there are no newlines at all, but text non-empty => 1 paragraph
        return nonEmptyLines == 0 && !text.trim().isEmpty() ? 1 : nonEmptyLines;
    }
}
