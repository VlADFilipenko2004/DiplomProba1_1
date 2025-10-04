package com.mapper;

import com.DTO.ApplicationDTOs;
import com.entity.Attachment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {
    ApplicationDTOs.AttachmentResponse toAttachmentResponse(Attachment attachment);
}