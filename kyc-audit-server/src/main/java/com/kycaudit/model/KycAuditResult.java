package com.kycaudit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "kyc_audit_results")
public class KycAuditResult {
    
    @Id
    private String auditId;
    private String batchId;
    private String kycId;
    private String applicantName;
    private LocalDate applicationDate;
    private List<String> currentPhotos;
    private List<HistoricalComparison> historicalComparisons;
    private AuditStatus status;
    private LocalDateTime createdAt;

    public static class HistoricalComparison {
        private String historicalKycId;
        private LocalDate historicalDate;
        private List<String> historicalPhotos;
        private List<SimilarityResult> similarities;

        public HistoricalComparison() {}

        public String getHistoricalKycId() { return historicalKycId; }
        public void setHistoricalKycId(String historicalKycId) { this.historicalKycId = historicalKycId; }
        
        public LocalDate getHistoricalDate() { return historicalDate; }
        public void setHistoricalDate(LocalDate historicalDate) { this.historicalDate = historicalDate; }
        
        public List<String> getHistoricalPhotos() { return historicalPhotos; }
        public void setHistoricalPhotos(List<String> historicalPhotos) { this.historicalPhotos = historicalPhotos; }
        
        public List<SimilarityResult> getSimilarities() { return similarities; }
        public void setSimilarities(List<SimilarityResult> similarities) { this.similarities = similarities; }
    }

    public static class SimilarityResult {
        private int currentPhotoIndex;
        private int historicalPhotoIndex;
        private double similarityScore;

        public SimilarityResult() {}

        public SimilarityResult(int currentPhotoIndex, int historicalPhotoIndex, double similarityScore) {
            this.currentPhotoIndex = currentPhotoIndex;
            this.historicalPhotoIndex = historicalPhotoIndex;
            this.similarityScore = similarityScore;
        }

        public int getCurrentPhotoIndex() { return currentPhotoIndex; }
        public void setCurrentPhotoIndex(int currentPhotoIndex) { this.currentPhotoIndex = currentPhotoIndex; }
        
        public int getHistoricalPhotoIndex() { return historicalPhotoIndex; }
        public void setHistoricalPhotoIndex(int historicalPhotoIndex) { this.historicalPhotoIndex = historicalPhotoIndex; }
        
        public double getSimilarityScore() { return similarityScore; }
        public void setSimilarityScore(double similarityScore) { this.similarityScore = similarityScore; }
    }

    public enum AuditStatus {
        NORMAL, SUSPICIOUS
    }

    public KycAuditResult() {
        this.createdAt = LocalDateTime.now();
        this.status = AuditStatus.NORMAL;
    }

    public String getAuditId() { return auditId; }
    public void setAuditId(String auditId) { this.auditId = auditId; }
    
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    
    public String getKycId() { return kycId; }
    public void setKycId(String kycId) { this.kycId = kycId; }
    
    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
    
    public List<String> getCurrentPhotos() { return currentPhotos; }
    public void setCurrentPhotos(List<String> currentPhotos) { this.currentPhotos = currentPhotos; }
    
    public List<HistoricalComparison> getHistoricalComparisons() { return historicalComparisons; }
    public void setHistoricalComparisons(List<HistoricalComparison> historicalComparisons) { this.historicalComparisons = historicalComparisons; }
    
    public AuditStatus getStatus() { return status; }
    public void setStatus(AuditStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}