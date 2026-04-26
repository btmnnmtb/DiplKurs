package com.example.Dipl.DTOModel;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MobileVideoStartDto {
    private Integer registrationId;
    private String roomId;
    private Integer currentUserId;
    private String currentUserName;
}