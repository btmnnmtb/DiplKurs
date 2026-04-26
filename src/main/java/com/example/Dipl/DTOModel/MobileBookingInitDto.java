package com.example.Dipl.DTOModel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class MobileBookingInitDto {
    private FormDataDto formData;
    private boolean hasFormData;
    private List<MobileAvailableSlotDto> slots;
    private List<MobileLocationDto> locations;
}