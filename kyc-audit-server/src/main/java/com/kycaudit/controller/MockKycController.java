package com.kycaudit.controller;

import com.kycaudit.model.KycRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/kyc")
@CrossOrigin(origins = "*")
public class MockKycController {

    private final List<KycRequest> mockKycData;

    public MockKycController() {
        this.mockKycData = generateMockData();
    }

    @GetMapping("/list")
    public ResponseEntity<List<KycRequest>> getKycRequestsList(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<KycRequest> filteredRequests = mockKycData.stream()
                .filter(kyc -> !kyc.getApplicationDate().isBefore(startDate) && 
                              !kyc.getApplicationDate().isAfter(endDate))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(filteredRequests);
    }

    @GetMapping("/{id}")
    public ResponseEntity<KycRequest> getKycRequestById(@PathVariable String id) {
        return mockKycData.stream()
                .filter(kyc -> kyc.getKycId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-applicant")
    public ResponseEntity<List<KycRequest>> getKycRequestsByApplicant(
            @RequestParam String applicantName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beforeDate) {
        
        List<KycRequest> historicalRequests = mockKycData.stream()
                .filter(kyc -> kyc.getApplicantName().equalsIgnoreCase(applicantName) &&
                              kyc.getBirthDate().equals(birthDate) &&
                              kyc.getApplicationDate().isBefore(beforeDate))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(historicalRequests);
    }

    private List<KycRequest> generateMockData() {
        List<KycRequest> mockData = new ArrayList<>();
        
        mockData.add(new KycRequest(
                "kyc-001",
                "John Doe",
                LocalDate.of(1990, 5, 15),
                LocalDate.of(2024, 1, 15),
                List.of("https://example.com/photos/john_doe_1.jpg", "https://example.com/photos/john_doe_1_id.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-002",
                "Jane Smith",
                LocalDate.of(1985, 8, 22),
                LocalDate.of(2024, 1, 16),
                List.of("https://example.com/photos/jane_smith_1.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-003",
                "John Doe",
                LocalDate.of(1990, 5, 15),
                LocalDate.of(2023, 6, 10),
                List.of("https://example.com/photos/john_doe_old_1.jpg", "https://example.com/photos/john_doe_old_id.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-004",
                "Alice Johnson",
                LocalDate.of(1992, 3, 8),
                LocalDate.of(2024, 1, 17),
                List.of("https://example.com/photos/alice_johnson_1.jpg"),
                "PENDING"
        ));
        
        mockData.add(new KycRequest(
                "kyc-005",
                "Bob Wilson",
                LocalDate.of(1988, 11, 30),
                LocalDate.of(2024, 1, 18),
                List.of("https://example.com/photos/bob_wilson_1.jpg", "https://example.com/photos/bob_wilson_1_id.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-006",
                "Jane Smith",
                LocalDate.of(1985, 8, 22),
                LocalDate.of(2023, 4, 12),
                List.of("https://example.com/photos/jane_smith_old_1.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-007",
                "Charlie Brown",
                LocalDate.of(1995, 7, 4),
                LocalDate.of(2024, 1, 19),
                List.of("https://example.com/photos/charlie_brown_1.jpg"),
                "REJECTED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-008",
                "David Lee",
                LocalDate.of(1991, 12, 25),
                LocalDate.of(2024, 1, 20),
                List.of("https://example.com/photos/david_lee_1.jpg", "https://example.com/photos/david_lee_1_passport.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-009",
                "Emma Davis",
                LocalDate.of(1993, 2, 14),
                LocalDate.of(2024, 1, 21),
                List.of("https://example.com/photos/emma_davis_1.jpg"),
                "APPROVED"
        ));
        
        mockData.add(new KycRequest(
                "kyc-010",
                "Frank Miller",
                LocalDate.of(1987, 9, 18),
                LocalDate.of(2024, 1, 22),
                List.of("https://example.com/photos/frank_miller_1.jpg", "https://example.com/photos/frank_miller_1_license.jpg"),
                "PENDING"
        ));
        
        return mockData;
    }
}