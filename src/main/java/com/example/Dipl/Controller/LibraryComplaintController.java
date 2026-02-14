package com.example.Dipl.Controller;

import com.example.Dipl.service.LibraryComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
@RequestMapping("/library")
public class LibraryComplaintController {

    private final LibraryComplaintService complaintService;

    @GetMapping("/{id}/complaint/check")
    @ResponseBody
    public java.util.Map<String, Object> check(@PathVariable("id") Integer libraryId,
                                               Authentication auth) {
        boolean exists = complaintService.hasComplaint(libraryId, auth.getName());
        return java.util.Map.of("exists", exists);
    }

    @PostMapping("/{id}/complaint")
    @ResponseBody
    public java.util.Map<String, Object> complain(@PathVariable("id") Integer libraryId,
                                                  @RequestParam("text") String text,
                                                  Authentication auth) {

        complaintService.createComplaint(libraryId, auth.getName(), text);
        return java.util.Map.of("ok", true);
    }
}

