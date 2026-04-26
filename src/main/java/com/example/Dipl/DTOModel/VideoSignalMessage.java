package com.example.Dipl.DTOModel;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VideoSignalMessage {
    private String type;
    private String roomId;
    private Integer senderId;
    private String senderName;
    private Integer targetId;
    private Object payload;
}