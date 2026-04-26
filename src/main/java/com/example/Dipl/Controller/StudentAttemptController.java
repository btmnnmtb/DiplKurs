package com.example.Dipl.Controller;

import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.TestPassingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class StudentAttemptController {

    private final TestPassingService testPassingService;
    private final UsersRepository usersRepository;

    @GetMapping("/tests/{testId}/start")
    public String start(@PathVariable Integer testId, Authentication auth) {
        Users student = usersRepository.findByEmail(auth.getName()).orElseThrow();
        Integer attemptId = testPassingService.startAttempt(testId, student).getId();
        return "redirect:/attempts/" + attemptId;
    }
    @GetMapping("/attempts/{attemptId}")
    public String question(@PathVariable Integer attemptId, Model model) {
        var q = testPassingService.getCurrentQuestion(attemptId);

        if (q == null) {
            return "redirect:/attempts/" + attemptId + "/result";
        }

        model.addAttribute("attemptId", attemptId);
        model.addAttribute("q", q);
        return "attempt-question";
    }

    @PostMapping("/attempts/{attemptId}/answer")
    public String answer(@PathVariable Integer attemptId,
                         @RequestParam Integer questionId,
                         @RequestParam(required = false) Integer selectedOptionId,
                         @RequestParam(required = false) String freeTextAnswer,
                         @RequestParam(required = false) Integer scaleValue) {

        testPassingService.saveAnswer(attemptId, questionId, selectedOptionId, freeTextAnswer, scaleValue);


        return "redirect:/attempts/" + attemptId;
    }

    @GetMapping("/attempts/{attemptId}/result")
    public String result(@PathVariable Integer attemptId, Model model) {


        model.addAttribute("attemptId", attemptId);
        return "attempt-result";
    }
    @GetMapping("/attempt-result")
    public String attemptResult(Model model) {
        return "attempt-result";
    }
}