package com.example.Dipl.DTOModel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MobileApiMessageDto {
    private boolean success;
    private String message;
}