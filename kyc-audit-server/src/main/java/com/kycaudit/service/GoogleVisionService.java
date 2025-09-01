package com.kycaudit.service;

import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Service
@ConditionalOnProperty(name = "google.cloud.vision.enabled", havingValue = "true")
public class GoogleVisionService implements PhotoComparisonService {
    
    private static final Logger logger = LoggerFactory.getLogger(GoogleVisionService.class);

    @Override
    public ComparisonResult compareFaces(String targetPhotoUrl, List<String> comparisonPhotoUrls) {
        List<SimilarityScore> similarities = new ArrayList<>();
        
        try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
            ByteString targetImageData = loadImageFromUrl(targetPhotoUrl);
            Image targetImage = Image.newBuilder().setContent(targetImageData).build();
            
            AnnotateImageRequest targetRequest = AnnotateImageRequest.newBuilder()
                    .addFeatures(Feature.newBuilder().setType(Feature.Type.FACE_DETECTION).build())
                    .setImage(targetImage)
                    .build();
            
            BatchAnnotateImagesResponse targetResponse = vision.batchAnnotateImages(List.of(targetRequest));
            List<FaceAnnotation> targetFaces = targetResponse.getResponses(0).getFaceAnnotationsList();
            
            if (targetFaces.isEmpty()) {
                logger.warn("No face detected in target image");
                return new ComparisonResult("No face detected in target image");
            }
            
            for (int i = 0; i < comparisonPhotoUrls.size(); i++) {
                try {
                    ByteString comparisonImageData = loadImageFromUrl(comparisonPhotoUrls.get(i));
                    Image comparisonImage = Image.newBuilder().setContent(comparisonImageData).build();
                    
                    AnnotateImageRequest comparisonRequest = AnnotateImageRequest.newBuilder()
                            .addFeatures(Feature.newBuilder().setType(Feature.Type.FACE_DETECTION).build())
                            .setImage(comparisonImage)
                            .build();
                    
                    BatchAnnotateImagesResponse comparisonResponse = vision.batchAnnotateImages(List.of(comparisonRequest));
                    List<FaceAnnotation> comparisonFaces = comparisonResponse.getResponses(0).getFaceAnnotationsList();
                    
                    if (!comparisonFaces.isEmpty()) {
                        double similarity = calculateFaceSimilarity(targetFaces.get(0), comparisonFaces.get(0));
                        similarities.add(new SimilarityScore(i, similarity, 0.9));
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
        return "Google Cloud Vision";
    }

    private ByteString loadImageFromUrl(String imageUrl) throws IOException {
        URL url = new URL(imageUrl);
        return ByteString.readFrom(url.openStream());
    }

    private double calculateFaceSimilarity(FaceAnnotation face1, FaceAnnotation face2) {
        double confidence1 = face1.getDetectionConfidence();
        double confidence2 = face2.getDetectionConfidence();
        
        return Math.min(confidence1, confidence2);
    }
}