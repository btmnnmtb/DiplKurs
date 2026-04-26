package com.example.Dipl.Controller;

import com.example.Dipl.service.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class BackupController {

    private final BackupService backupService;

    @PostMapping("/backup")
    public String createBackup(RedirectAttributes redirectAttributes) {
        try {
            backupService.createBackup();
            redirectAttributes.addFlashAttribute("successMessage", "Бэкап базы данных успешно создан");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Не удалось создать бэкап: " + e.getMessage());
        }

        return "redirect:/admin";
    }

    @PostMapping("/restore")
    public String restoreBackup(@RequestParam("backupFile") MultipartFile backupFile,
                                RedirectAttributes redirectAttributes) {
        try {
            backupService.restoreBackup(backupFile);
            redirectAttributes.addFlashAttribute("successMessage", "База данных успешно восстановлена из бэкапа");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Не удалось восстановить БД: " + e.getMessage());
        }

        return "redirect:/admin";
    }
}