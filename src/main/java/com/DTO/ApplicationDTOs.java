package com.DTO;

import com.enums.ApplicationStatus;
import com.enums.AttachmentCategory;
import com.enums.OperationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

public class ApplicationDTOs {

    @Data
    public static class ApplicationCreateRequest {
        @NotNull(message = "ID объекта недвижимости обязательно")
        private Long propertyId;

        @NotNull(message = "Тип операции обязателен")
        private OperationType operationType;
    }

    @Data
    public static class ApplicationListItemResponse {
        private Long id;
        private OperationType operationType;
        private ApplicationStatus status;
        private String propertyAddress;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class AttachmentResponse {
        private Long id;
        private AttachmentCategory category;
        private String originalFileName;
    }

    @Data
    public static class ApplicationDetailsResponse extends ApplicationListItemResponse {
        private ProfileDTO applicant;
        private List<AttachmentResponse> attachments;
        private String rejectionReason;
    }

    @Data
    public static class RejectionRequest {
        @NotBlank(message = "Причина отказа не может быть пустой")
        private String reason;
    }
}