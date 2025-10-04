package com.mapper;

import com.DTO.ProfileDTO;
import com.entity.Role;
import com.entity.User;
import org.mapstruct.Mapper;
// Аннотация @Mapping здесь больше не нужна

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    // Мы УБРАЛИ аннотацию @Mapping отсюда.
    // MapStruct сам поймет, как преобразовать поле 'roles',
    // используя вспомогательный метод ниже.
    ProfileDTO toProfileDto(User user);

    // ДОБАВЛЯЕМ этот вспомогательный метод
    default String mapRoleToString(Role role) {
        if (role == null) {
            return null;
        }
        return role.getName();
    }
}