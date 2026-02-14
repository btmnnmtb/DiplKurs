package com.example.Dipl.DTOModel;

import lombok.*;
import java.time.OffsetDateTime;

@Data @AllArgsConstructor @NoArgsConstructor
public class ComplaintViewDto {
    private Integer idComplaint;
    private String complaintText;
    private OffsetDateTime createdAt;
    private OffsetDateTime resolvedAt;
    private String authorEmail;
    private String authorName;
    private String authorSurname;
    private String libraryTitle;
}
