package com.kycaudit.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PhotoComparisonServiceFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(PhotoComparisonServiceFactory.class);
    
    private final List<PhotoComparisonService> photoComparisonServices;
    
    @Value("${photo.comparison.service:aws}")
    private String defaultServiceName;

    @Autowired
    public PhotoComparisonServiceFactory(List<PhotoComparisonService> photoComparisonServices) {
        this.photoComparisonServices = photoComparisonServices;
    }

    public PhotoComparisonService getService(String serviceName) {
        String serviceToUse = serviceName != null ? serviceName : defaultServiceName;
        
        Optional<PhotoComparisonService> service = photoComparisonServices.stream()
                .filter(s -> s.getServiceName().toLowerCase().contains(serviceToUse.toLowerCase()))
                .findFirst();
        
        if (service.isPresent()) {
            logger.info("Using photo comparison service: {}", service.get().getServiceName());
            return service.get();
        }
        
        if (!photoComparisonServices.isEmpty()) {
            PhotoComparisonService fallback = photoComparisonServices.get(0);
            logger.warn("Service '{}' not found, using fallback: {}", serviceToUse, fallback.getServiceName());
            return fallback;
        }
        
        throw new IllegalStateException("No photo comparison services available");
    }

    public PhotoComparisonService getDefaultService() {
        return getService(null);
    }

    public List<String> getAvailableServices() {
        return photoComparisonServices.stream()
                .map(PhotoComparisonService::getServiceName)
                .toList();
    }
}