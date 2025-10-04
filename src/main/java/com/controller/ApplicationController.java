package com.controller;

import com.DTO.ActDTOs;
import com.DTO.ApplicationDTOs;
import com.enums.AttachmentCategory;
import com.service.ApplicationService;
import com.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final FileStorageService fileStorageService;

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApplicationDTOs.ApplicationDetailsResponse> createApplication(
            @Valid @RequestBody ApplicationDTOs.ApplicationCreateRequest request, Principal principal) {
        return ResponseEntity.ok(applicationService.createApplication(request, principal.getName()));
    }

    @GetMapping
    public ResponseEntity<List<ApplicationDTOs.ApplicationListItemResponse>> getCurrentUserApplications(Principal principal) {
        return ResponseEntity.ok(applicationService.getApplicationsForCurrentUser(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDTOs.ApplicationDetailsResponse> getApplicationDetails(
            @PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(applicationService.getApplicationDetails(id, principal.getName()));
    }

    @PutMapping("/{id}/approve-by-jhes")
    @PreAuthorize("hasRole('ZHES')")
    public ResponseEntity<Void> approveByZhes(@PathVariable Long id, Principal principal) {
        applicationService.approveByZhes(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reject-by-jhes")
    @PreAuthorize("hasRole('ZHES')")
    public ResponseEntity<Void> rejectByZhes(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationDTOs.RejectionRequest request,
            Principal principal) {
        applicationService.rejectByZhes(id, request.getReason(), principal.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/appeal")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Void> submitAppeal(@PathVariable Long id, Principal principal) {
        applicationService.submitAppeal(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/approve-by-bti")
    @PreAuthorize("hasRole('BTI')")
    public ResponseEntity<Void> approveByBti(
            @PathVariable Long id,
            @Valid @RequestBody ActDTOs.ActCreateRequest request,
            Principal principal) {
        applicationService.approveByBti(id, request, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reject-by-bti")
    @PreAuthorize("hasRole('BTI')")
    public ResponseEntity<Void> rejectByBti(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationDTOs.RejectionRequest request,
            Principal principal) {
        applicationService.rejectByBti(id, request.getReason(), principal.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/attachments")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApplicationDTOs.AttachmentResponse> addAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") AttachmentCategory category,
            Principal principal) {
        return ResponseEntity.ok(applicationService.addAttachment(id, file, category, principal.getName()));
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long attachmentId) {
        // Здесь нужна логика для поиска attachment, получения его filePath
        // и проверки прав доступа перед тем как отдать файл
        // Attachment attachment = attachmentRepository.findById(attachmentId).orElseThrow();
        // Resource resource = fileStorageService.loadFileAsResource(attachment.getFilePath());
        // return ResponseEntity.ok()...
        return ResponseEntity.notFound().build(); // Заглушка
    }
}