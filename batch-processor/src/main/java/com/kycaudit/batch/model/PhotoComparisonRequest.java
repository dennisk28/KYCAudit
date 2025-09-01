package com.kycaudit.batch.model;

import java.util.List;

public class PhotoComparisonRequest {
    private String targetPhotoUrl;
    private List<String> comparisonPhotoUrls;
    private String serviceProvider;
    private double threshold;

    public PhotoComparisonRequest() {}

    public PhotoComparisonRequest(String targetPhotoUrl, List<String> comparisonPhotoUrls, 
                                String serviceProvider, double threshold) {
        this.targetPhotoUrl = targetPhotoUrl;
        this.comparisonPhotoUrls = comparisonPhotoUrls;
        this.serviceProvider = serviceProvider;
        this.threshold = threshold;
    }

    public String getTargetPhotoUrl() { return targetPhotoUrl; }
    public void setTargetPhotoUrl(String targetPhotoUrl) { this.targetPhotoUrl = targetPhotoUrl; }
    
    public List<String> getComparisonPhotoUrls() { return comparisonPhotoUrls; }
    public void setComparisonPhotoUrls(List<String> comparisonPhotoUrls) { this.comparisonPhotoUrls = comparisonPhotoUrls; }
    
    public String getServiceProvider() { return serviceProvider; }
    public void setServiceProvider(String serviceProvider) { this.serviceProvider = serviceProvider; }
    
    public double getThreshold() { return threshold; }
    public void setThreshold(double threshold) { this.threshold = threshold; }
}

class PhotoComparisonResponse {
    private List<SimilarityScore> similarities;
    private boolean success;
    private String errorMessage;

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

    public PhotoComparisonResponse() {}

    public PhotoComparisonResponse(List<SimilarityScore> similarities) {
        this.similarities = similarities;
        this.success = true;
    }

    public PhotoComparisonResponse(String errorMessage) {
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