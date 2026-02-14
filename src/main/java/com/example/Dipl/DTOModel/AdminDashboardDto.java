package com.example.Dipl.DTOModel;// AdminDashboardDto.java
import lombok.*;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminDashboardDto {
    private long postsCount;

    private long complaintsTotal;
    private long complaintsOpen;

    private long pendingPsychologistsCount;

    private List<ComplaintViewDto> lastComplaints;
    private List<UserShortDto> pendingPsychologists;
}
