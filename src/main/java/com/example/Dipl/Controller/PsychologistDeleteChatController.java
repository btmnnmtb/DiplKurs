package com.example.Dipl.Controller;

import com.example.Dipl.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/psy/chat/delete-requests")
public class PsychologistDeleteChatController {

    private final ChatService chatService;

    @GetMapping
    public String page(Authentication auth, Model model) {
        model.addAttribute("requests",
                chatService.findPendingDeleteRequestsForPsychologist(auth.getName()));
        return "psy-chat-delete-requests";
    }

    @PostMapping("/{conversationId}/approve")
    public String approve(@PathVariable Integer conversationId,
                          Authentication auth,
                          RedirectAttributes ra) {
        try {
            chatService.deleteChatByPsychologist(auth.getName(), conversationId);
            ra.addFlashAttribute("success", "Удаление чата подтверждено");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/psy/chat/delete-requests";
    }

    @PostMapping("/{conversationId}/reject")
    public String reject(@PathVariable Integer conversationId,
                         Authentication auth,
                         RedirectAttributes ra) {
        try {
            chatService.rejectedChatByPsychologist(auth.getName(), conversationId);
            ra.addFlashAttribute("success", "Заявка на удаление отклонена");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/psy/chat/delete-requests";
    }
}