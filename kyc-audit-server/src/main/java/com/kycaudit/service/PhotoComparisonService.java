package com.kycaudit.service;

import java.util.List;

public interface PhotoComparisonService {
    
    ComparisonResult compareFaces(String targetPhotoUrl, List<String> comparisonPhotoUrls);
    
    ComparisonResult compareTwoFaces(String targetPhotoUrl, String comparisonPhotoUrl);
    
    String getServiceName();
    
    public static class ComparisonResult {
        private List<SimilarityScore> similarities;
        private boolean success;
        private String errorMessage;

        public ComparisonResult() {}

        public ComparisonResult(List<SimilarityScore> similarities) {
            this.similarities = similarities;
            this.success = true;
        }

        public ComparisonResult(String errorMessage) {
            this.errorMessage = errorMessage;
            this.success = false;
        }

        public List<SimilarityScore> getSimilarities() { return similarities; }
        public void setSimilarities(List<SimilarityScore> similarities) { this.similarities = similarities; }
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }

    public static class SimilarityScore {
        private int comparisonPhotoIndex;
        private double similarityScore;
        private double confidence;

        public SimilarityScore() {}

        public SimilarityScore(int comparisonPhotoIndex, double similarityScore, double confidence) {
            this.comparisonPhotoIndex = comparisonPhotoIndex;
            this.similarityScore = similarityScore;
            this.confidence = confidence;
        }

        public int getComparisonPhotoIndex() { return comparisonPhotoIndex; }
        public void setComparisonPhotoIndex(int comparisonPhotoIndex) { this.comparisonPhotoIndex = comparisonPhotoIndex; }
        
        public double getSimilarityScore() { return similarityScore; }
        public void setSimilarityScore(double similarityScore) { this.similarityScore = similarityScore; }
        
        public double getConfidence() { return confidence; }
        public void setConfidence(double confidence) { this.confidence = confidence; }
    }
}