package com.kycaudit.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
@ConditionalOnProperty(name = "aws.rekognition.enabled", havingValue = "true", matchIfMissing = true)
public class AwsRekognitionService implements PhotoComparisonService {
    
    private static final Logger logger = LoggerFactory.getLogger(AwsRekognitionService.class);
    private final RekognitionClient rekognitionClient;

    public AwsRekognitionService() {
        this.rekognitionClient = RekognitionClient.builder()
                .region(Region.US_EAST_1)
                .build();
    }

    @Override
    public ComparisonResult compareFaces(String targetPhotoUrl, List<String> comparisonPhotoUrls) {
        List<SimilarityScore> similarities = new ArrayList<>();
        
        try {
            SdkBytes targetImage = loadImageFromUrl(targetPhotoUrl);
            
            for (int i = 0; i < comparisonPhotoUrls.size(); i++) {
                SdkBytes comparisonImage = loadImageFromUrl(comparisonPhotoUrls.get(i));
                
                try {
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
                    } else {
                        similarities.add(new SimilarityScore(i, 0.0, 0.0));
                    }
                } catch (Exception e) {
                    logger.error("Failed to compare faces for image {}: {}", i, e.getMessage());
                    similarities.add(new SimilarityScore(i, 0.0, 0.0));
                }
            }
            
            return new ComparisonResult(similarities);
        } catch (Exception e) {
            logger.error("Failed to perform face comparison: {}", e.getMessage());
            return new ComparisonResult("Failed to perform face comparison: " + e.getMessage());
        }
    }

    @Override
    public ComparisonResult compareTwoFaces(String targetPhotoUrl, String comparisonPhotoUrl) {
        return compareFaces(targetPhotoUrl, List.of(comparisonPhotoUrl));
    }

    @Override
    public String getServiceName() {
        return "AWS Rekognition";
    }

    private SdkBytes loadImageFromUrl(String imageUrl) throws IOException {
        URL url = new URL(imageUrl);
        return SdkBytes.fromInputStream(url.openStream());
    }
}