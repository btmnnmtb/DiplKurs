package com.example.Dipl.DTOModel;

import com.example.Dipl.model.Complaint;
import com.example.Dipl.model.Users;
import com.example.Dipl.model.Complaint;
import com.example.Dipl.model.Users;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ComplaintsDashboard {
    private final List<Users> targets;
    private final Map<Integer, List<Complaint>> complaintsByTargetId;
    private final Map<Integer, Long> countsByTargetId;
}