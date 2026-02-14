package com.example.Dipl.Controller;

import com.example.Dipl.service.LibraryComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/complaints")
public class AdminLibraryController {

    private final LibraryComplaintService libraryComplaintService;

    @PostMapping("/{id}/resolve")
    public String resolve(@PathVariable Integer id,
                          @RequestHeader(value="Referer", required=false) String ref) {

        libraryComplaintService.resolve(id);
        return "redirect:" + (ref != null ? ref : "/library");
    }
}
