package com.example.wordcounter;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.wordcounter.model.AnalysisRequest;
import com.example.wordcounter.model.AnalysisResponse;
import com.example.wordcounter.service.AnalysisService;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private static final Logger LOGGER = Logger.getLogger(AnalysisController.class.getName());
    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze-text")
    public AnalysisResponse analyzeText(@RequestBody AnalysisRequest request) {
        if (request == null || request.text() == null) {
            return AnalysisResponse.createErrorResponse();
        }
        return analysisService.analyze(request.text());
    }

    @PostMapping("/analyze-file")
    public AnalysisResponse analyzeFile(@RequestParam("file") MultipartFile file) {
        try {
            return analysisService.analyzeFile(file);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing file: " + file.getOriginalFilename(), e);
            return AnalysisResponse.createErrorResponse();
        }
    }
}

