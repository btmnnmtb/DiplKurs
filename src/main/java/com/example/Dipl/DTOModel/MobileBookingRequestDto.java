package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MobileBookingRequestDto {

    @NotNull(message = "Не выбран слот")
    private Integer slotId;

    @NotNull(message = "Не выбрана локация")
    private Integer locationId;

    @NotNull(message = "Не выбран психолог")
    private Integer psychologistId;
}