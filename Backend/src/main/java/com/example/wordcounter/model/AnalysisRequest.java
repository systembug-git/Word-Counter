package com.example.wordcounter.model;

/**
 * Represents the incoming request from the frontend when analyzing text.
 * The 'text' field must match the key in the JSON body.
 */
public record AnalysisRequest(String text) {
}

