package com.kycaudit.batch.model;

import java.time.LocalDate;
import java.util.List;

public class KycRequestBatch {
    private String kycId;
    private String applicantName;
    private LocalDate birthDate;
    private LocalDate applicationDate;
    private List<String> photos;
    private String status;

    public KycRequestBatch() {}

    public KycRequestBatch(String kycId, String applicantName, LocalDate birthDate, 
                          LocalDate applicationDate, List<String> photos, String status) {
        this.kycId = kycId;
        this.applicantName = applicantName;
        this.birthDate = birthDate;
        this.applicationDate = applicationDate;
        this.photos = photos;
        this.status = status;
    }

    public String getKycId() { return kycId; }
    public void setKycId(String kycId) { this.kycId = kycId; }
    
    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
    
    public List<String> getPhotos() { return photos; }
    public void setPhotos(List<String> photos) { this.photos = photos; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    @Override
    public String toString() {
        return "KycRequestBatch{" +
                "kycId='" + kycId + '\'' +
                ", applicantName='" + applicantName + '\'' +
                ", applicationDate=" + applicationDate +
                ", photos=" + (photos != null ? photos.size() + " photos" : "no photos") +
                '}';
    }
}