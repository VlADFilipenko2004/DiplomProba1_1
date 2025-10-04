package com.mapper;

import com.DTO.ApplicationDTOs;
import com.entity.Application;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProfileMapper.class, AttachmentMapper.class})
public interface ApplicationMapper {

    @Mapping(source = "property.fullAddress", target = "propertyAddress")
    ApplicationDTOs.ApplicationListItemResponse toListItemResponse(Application application);

    @Mapping(source = "property.fullAddress", target = "propertyAddress")
    ApplicationDTOs.ApplicationDetailsResponse toDetailsResponse(Application application);
}