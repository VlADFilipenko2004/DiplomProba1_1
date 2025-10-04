package com.service;

import com.DTO.ActDTOs;
import com.DTO.ApplicationDTOs;
import com.entity.*;
import com.enums.ApplicationStatus;
import com.enums.AttachmentCategory;
import com.mapper.ApplicationMapper;
import com.repo.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final AttachmentRepository attachmentRepository;
    private final ApplicationHistoryRepository historyRepository;
    private final ActRepository actRepository;
    private final ApplicationMapper applicationMapper;
    private final FileStorageService fileStorageService;

    // CREATE
    public ApplicationDTOs.ApplicationDetailsResponse createApplication(ApplicationDTOs.ApplicationCreateRequest request, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new EntityNotFoundException("Объект недвижимости с ID " + request.getPropertyId() + " не найден"));

        if (!property.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Вы не можете создавать заявление для чужого объекта недвижимости");
        }

        Application app = new Application();
        app.setApplicant(user);
        app.setProperty(property);
        app.setOperationType(request.getOperationType());
        app.setStatus(ApplicationStatus.ZHES_REVIEW);

        Application savedApp = applicationRepository.save(app);
        logHistory(savedApp, "Заявление создано и направлено в ЖЭС", user);

        return applicationMapper.toDetailsResponse(savedApp);
    }

    // READ
    public List<ApplicationDTOs.ApplicationListItemResponse> getApplicationsForCurrentUser(String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        String userRole = user.getRoles().iterator().next().getName();

        List<Application> applications;
        switch (userRole) {
            case "ROLE_CLIENT":
                applications = applicationRepository.findAllByApplicantId(user.getId());
                break;
            case "ROLE_ZHES":
                applications = applicationRepository.findAllByStatusIn(List.of(ApplicationStatus.ZHES_REVIEW));
                break;
            case "ROLE_BTI":
                applications = applicationRepository.findAllByStatusIn(List.of(ApplicationStatus.BTI_REVIEW, ApplicationStatus.APPEALED));
                break;
            default:
                applications = List.of();
                break;
        }
        return applications.stream().map(applicationMapper::toListItemResponse).toList();
    }

    public ApplicationDTOs.ApplicationDetailsResponse getApplicationDetails(Long applicationId, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        // Проверка прав доступа
        boolean isOwner = application.getApplicant().getId().equals(user.getId());
        String userRole = user.getRoles().iterator().next().getName();
        boolean hasAccess = isOwner || userRole.equals("ROLE_ZHES") || userRole.equals("ROLE_BTI");

        if (!hasAccess) {
            throw new AccessDeniedException("У вас нет прав для просмотра этого заявления");
        }

        return applicationMapper.toDetailsResponse(application);
    }


    // UPDATE (STATUS CHANGES)
    public void approveByZhes(Long applicationId, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        if (application.getStatus() != ApplicationStatus.ZHES_REVIEW) {
            throw new IllegalStateException("Заявление не находится на рассмотрении ЖЭС");
        }

        application.setStatus(ApplicationStatus.BTI_REVIEW);
        applicationRepository.save(application);
        logHistory(application, "Согласовано ЖЭС и направлено в БТИ", user);
    }

    public void rejectByZhes(Long applicationId, String reason, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        if (application.getStatus() != ApplicationStatus.ZHES_REVIEW) {
            throw new IllegalStateException("Заявление не находится на рассмотрении ЖЭС");
        }

        application.setStatus(ApplicationStatus.REJECTED_BY_ZHES);
        application.setRejectionReason(reason);
        applicationRepository.save(application);
        logHistory(application, "Отказано ЖЭС. Причина: " + reason, user);
    }

    public void submitAppeal(Long applicationId, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        if (!application.getApplicant().getId().equals(user.getId())) {
            throw new AccessDeniedException("Вы можете обжаловать только свои заявления");
        }
        if (application.getStatus() != ApplicationStatus.REJECTED_BY_ZHES) {
            throw new IllegalStateException("Обжаловать можно только заявление, отклоненное ЖЭС");
        }

        application.setStatus(ApplicationStatus.APPEALED);
        application.setRejectionReason(null);
        applicationRepository.save(application);
        logHistory(application, "Подана жалоба на решение ЖЭС. Заявление направлено в БТИ", user);
    }

    public void approveByBti(Long applicationId, ActDTOs.ActCreateRequest actRequest, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        if (application.getStatus() != ApplicationStatus.BTI_REVIEW && application.getStatus() != ApplicationStatus.APPEALED) {
            throw new IllegalStateException("Заявление не находится на рассмотрении БТИ");
        }

        application.setStatus(ApplicationStatus.APPROVED);
        applicationRepository.save(application);

        Act act = new Act();
        act.setApplication(application);
        act.setInspectionDate1(actRequest.getInspectionDate1());
        act.setInspectionDate2(actRequest.getInspectionDate2());
        actRepository.save(act);

        logHistory(application, "Согласовано БТИ. Назначены даты визита.", user);
    }

    public void rejectByBti(Long applicationId, String reason, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        if (application.getStatus() != ApplicationStatus.BTI_REVIEW && application.getStatus() != ApplicationStatus.APPEALED) {
            throw new IllegalStateException("Заявление не находится на рассмотрении БТИ");
        }

        application.setStatus(ApplicationStatus.REJECTED_BY_BTI);
        application.setRejectionReason(reason);
        applicationRepository.save(application);
        logHistory(application, "Отказано БТИ. Причина: " + reason, user);
    }

    // ATTACHMENTS
    public ApplicationDTOs.AttachmentResponse addAttachment(Long applicationId, MultipartFile file, AttachmentCategory category, String passportIdentifier) {
        User user = findUserByPassportId(passportIdentifier);
        Application application = findApplicationById(applicationId);

        if (!application.getApplicant().getId().equals(user.getId())) {
            throw new AccessDeniedException("Вы можете добавлять файлы только к своим заявлениям");
        }
        if (application.getStatus() != ApplicationStatus.ZHES_REVIEW) {
            throw new IllegalStateException("Добавлять файлы можно только к заявлениям в статусе 'На рассмотрении у ЖЭС'");
        }

        String filePath = fileStorageService.storeFile(file, applicationId);

        Attachment attachment = new Attachment();
        attachment.setApplication(application);
        attachment.setCategory(category);
        attachment.setOriginalFileName(file.getOriginalFilename());
        attachment.setFilePath(filePath);
        attachmentRepository.save(attachment);

        logHistory(application, "Добавлен файл: " + file.getOriginalFilename(), user);
        // Здесь можно использовать маппер, если он создан
        ApplicationDTOs.AttachmentResponse response = new ApplicationDTOs.AttachmentResponse();
        response.setId(attachment.getId());
        response.setCategory(attachment.getCategory());
        response.setOriginalFileName(attachment.getOriginalFileName());
        return response;
    }


    // PRIVATE HELPERS
    private User findUserByPassportId(String passportIdentifier) {
        return userRepository.findByPassportIdentifier(passportIdentifier)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
    }

    private Application findApplicationById(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Заявление с ID " + applicationId + " не найдено"));
    }

    private void logHistory(Application application, String description, User actor) {
        ApplicationHistory history = ApplicationHistory.builder()
                .application(application)
                .status(application.getStatus().name())
                .description(description)
                .actorName(actor.getFullName())
                .build();
        historyRepository.save(history);
    }
}