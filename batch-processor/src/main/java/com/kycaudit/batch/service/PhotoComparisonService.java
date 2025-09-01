package com.kycaudit.batch.service;

import com.kycaudit.batch.model.PhotoComparisonRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.*;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Service
public class PhotoComparisonService {
    
    private static final Logger logger = LoggerFactory.getLogger(PhotoComparisonService.class);
    
    private final RekognitionClient rekognitionClient;
    
    @Value("${aws.region:us-east-1}")
    private String awsRegion;

    public PhotoComparisonService() {
        this.rekognitionClient = RekognitionClient.builder()
                .region(Region.US_EAST_1)
                .build();
    }

    public ComparisonResult compareFaces(String targetPhotoUrl, List<String> comparisonPhotoUrls, String serviceProvider) {
        logger.debug("Comparing faces using service: {} for target photo with {} comparison photos", 
                    serviceProvider, comparisonPhotoUrls.size());
        
        switch (serviceProvider.toLowerCase()) {
            case "aws":
                return compareWithAws(targetPhotoUrl, comparisonPhotoUrls);
            case "google":
                return compareWithGoogle(targetPhotoUrl, comparisonPhotoUrls);
            default:
                logger.warn("Unknown photo comparison service: {}, defaulting to AWS", serviceProvider);
                return compareWithAws(targetPhotoUrl, comparisonPhotoUrls);
        }
    }

    private ComparisonResult compareWithAws(String targetPhotoUrl, List<String> comparisonPhotoUrls) {
        List<SimilarityScore> similarities = new ArrayList<>();
        
        try {
            SdkBytes targetImage = loadImageFromUrl(targetPhotoUrl);
            
            for (int i = 0; i < comparisonPhotoUrls.size(); i++) {
                try {
                    SdkBytes comparisonImage = loadImageFromUrl(comparisonPhotoUrls.get(i));
                    
                    CompareFacesRequest request = CompareFacesRequest.builder()
                            .sourceImage(Image.builder().bytes(targetImage).build())
                            .targetImage(Image.builder().bytes(comparisonImage).build())
                            .similarityThreshold(0.0f)
                            .build();

                    CompareFacesResponse response = rekognitionClient.compareFaces(request);
                    
                    if (!response.faceMatches().isEmpty()) {
                        CompareFacesMatch bestMatch = response.faceMatches().get(0);
                        double similarity = bestMatch.similarity() / 100.0;
                        double confidence = bestMatch.face().confidence() / 100.0;
                        
                        similarities.add(new SimilarityScore(i, similarity, confidence));
                        logger.debug("AWS comparison result for index {}: similarity={}, confidence={}", 
                                   i, similarity, confidence);
                    } else {
                        similarities.add(new SimilarityScore(i, 0.0, 0.0));
                        logger.debug("No face match found for comparison photo at index {}", i);
                    }
                    
                } catch (Exception e) {
                    logger.error("Failed to compare face at index {}", i, e);
                    similarities.add(new SimilarityScore(i, 0.0, 0.0));
                }
            }
            
            return new ComparisonResult(similarities);
            
        } catch (Exception e) {
            logger.error("Failed to perform AWS face comparison", e);
            return new ComparisonResult("AWS comparison failed: " + e.getMessage());
        }
    }

    private ComparisonResult compareWithGoogle(String targetPhotoUrl, List<String> comparisonPhotoUrls) {
        // Mock Google implementation for now
        logger.info("Google Cloud Vision comparison not implemented yet, returning mock results");
        
        List<SimilarityScore> similarities = new ArrayList<>();
        for (int i = 0; i < comparisonPhotoUrls.size(); i++) {
            // Mock similarity score between 0.5 and 0.9
            double mockSimilarity = 0.5 + (Math.random() * 0.4);
            similarities.add(new SimilarityScore(i, mockSimilarity, 0.9));
        }
        
        return new ComparisonResult(similarities);
    }

    private SdkBytes loadImageFromUrl(String imageUrl) throws IOException {
        try {
            URL url = new URL(imageUrl);
            return SdkBytes.fromInputStream(url.openStream());
        } catch (Exception e) {
            logger.error("Failed to load image from URL: {}", imageUrl, e);
            throw new IOException("Failed to load image", e);
        }
    }

    public static class ComparisonResult {
        private List<SimilarityScore> similarities;
        private boolean success;
        private String errorMessage;

        public ComparisonResult(List<SimilarityScore> similarities) {
            this.similarities = similarities;
            this.success = true;
        }

        public ComparisonResult(String errorMessage) {
            this.errorMessage = errorMessage;
            this.success = false;
        }

        public List<SimilarityScore> getSimilarities() { return similarities; }
        public boolean isSuccess() { return success; }
        public String getErrorMessage() { return errorMessage; }
    }

    public static class SimilarityScore {
        private int comparisonPhotoIndex;
        private double similarityScore;
        private double confidence;

        public SimilarityScore(int comparisonPhotoIndex, double similarityScore, double confidence) {
            this.comparisonPhotoIndex = comparisonPhotoIndex;
            this.similarityScore = similarityScore;
            this.confidence = confidence;
        }

        public int getComparisonPhotoIndex() { return comparisonPhotoIndex; }
        public double getSimilarityScore() { return similarityScore; }
        public double getConfidence() { return confidence; }
    }
}