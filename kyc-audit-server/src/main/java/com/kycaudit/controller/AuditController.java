package com.kycaudit.controller;

import com.kycaudit.model.KycAuditResult;
import com.kycaudit.repository.KycAuditResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "*")
public class AuditController {
    
    private final KycAuditResultRepository auditResultRepository;

    @Autowired
    public AuditController(KycAuditResultRepository auditResultRepository) {
        this.auditResultRepository = auditResultRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<KycAuditResult> getAuditResult(@PathVariable String id) {
        Optional<KycAuditResult> result = auditResultRepository.findById(id);
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}