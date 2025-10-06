package com.example.wordcounter.model;

/**
 * Represents the JSON response sent from the backend to the frontend.
 * Includes all the necessary calculated statistics.
 */
public record AnalysisResponse(
    long wordCount,
    long characterCount,
    long sentenceCount,
    long paragraphCount
) {
    /**
     * A helper method to create a response that signifies an error occurred.
     * The frontend can check for these specific values.
     */
    public static AnalysisResponse createErrorResponse() {
        return new AnalysisResponse(-1, -1, -1, -1);
    }
}

