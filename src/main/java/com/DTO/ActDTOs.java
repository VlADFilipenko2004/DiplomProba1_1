package com.DTO;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

public class ActDTOs {

    @Data
    public static class ActCreateRequest {
        @NotNull(message = "Первая дата визита обязательна")
        @Future(message = "Первая дата визита должна быть в будущем")
        private LocalDate inspectionDate1;

        @NotNull(message = "Вторая дата визита обязательна")
        @Future(message = "Вторая дата визита должна быть в будущем")
        private LocalDate inspectionDate2;
    }
}