package com.example.Dipl.Controller;

import com.example.Dipl.model.Test;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.AttemptAnswerRepository;
import com.example.Dipl.repository.TestAttemptsRepository;
import com.example.Dipl.repository.TestRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.projection.AssignedStudentProgressView;
import com.example.Dipl.repository.projection.AttemptAnswerDetailView;
import com.example.Dipl.repository.projection.PublicOptionStatView;
import com.example.Dipl.repository.projection.PublicScaleStatView;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/psy/tests")
public class PsyTestResultsController {

    private final UsersRepository usersRepository;
    private final TestRepository testRepository;
    private final TestAttemptsRepository testAttemptsRepository;
    private final AttemptAnswerRepository attemptAnswerRepository;

    @GetMapping("/{testId}/stats")
    public String publicStats(@PathVariable Integer testId,
                              Authentication auth,
                              Model model) {

        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Test test = testRepository.findFullById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));

        if (!"PUBLIC".equalsIgnoreCase(test.getVisibility().getNameVisibility())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Статистика доступна только для публичных тестов");
        }

        model.addAttribute("roles", users.getRole_id() != null ? users.getRole_id().getRoleName() : null);
        model.addAttribute("username", users.getName());
        model.addAttribute("test", test);
        model.addAttribute("attemptsCount", testAttemptsRepository.countFinishedAttempts(testId));

        List<PublicOptionStatView> optionStats = testRepository.findPublicOptionStats(testId);
        List<PublicScaleStatView> scaleStats = testRepository.findPublicScaleStats(testId);

        Map<String, Map<String, Long>> optionCharts = new LinkedHashMap<>();
        for (PublicOptionStatView row : optionStats) {
            optionCharts
                    .computeIfAbsent(row.getQuestionText(), k -> new LinkedHashMap<>())
                    .put(row.getOptionText(), row.getAnswersCount());
        }

        model.addAttribute("optionCharts", optionCharts);
        model.addAttribute("scaleStats", scaleStats);

        return "psy-test-public-stats";
    }

    @GetMapping("/{testId}/assigned-results")
    public String assignedResults(@PathVariable Integer testId,
                                  Authentication auth,
                                  Model model) {

        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Test test = testRepository.findFullById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));

        if (!"ASSIGNED".equalsIgnoreCase(test.getVisibility().getNameVisibility())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Эта страница только для назначенных тестов");
        }

        if (!test.getAuthor().getId().equals(users.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к результатам чужого теста");
        }

        List<AssignedStudentProgressView> results =
                testAttemptsRepository.findAssignedStudentsProgress(testId, users.getId());

        model.addAttribute("roles", users.getRole_id() != null ? users.getRole_id().getRoleName() : null);
        model.addAttribute("username", users.getName());
        model.addAttribute("test", test);
        model.addAttribute("results", results);

        return "psy-test-assigned-results";
    }

    @GetMapping("/{testId}/attempts/{attemptId}")
    public String attemptDetails(@PathVariable Integer testId,
                                 @PathVariable Integer attemptId,
                                 Authentication auth,
                                 Model model) {

        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Test test = testRepository.findFullById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));

        if (!"ASSIGNED".equalsIgnoreCase(test.getVisibility().getNameVisibility())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Детальные ответы доступны только для ASSIGNED");
        }

        if (!test.getAuthor().getId().equals(users.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа");
        }

        boolean canView = testAttemptsRepository.canAuthorViewAttempt(testId, attemptId, users.getId());
        if (!canView) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Попытка недоступна");
        }

        List<AttemptAnswerDetailView> answers = attemptAnswerRepository.findAttemptDetails(attemptId);

        model.addAttribute("roles", users.getRole_id() != null ? users.getRole_id().getRoleName() : null);
        model.addAttribute("username", users.getName());
        model.addAttribute("test", test);
        model.addAttribute("attemptId", attemptId);
        model.addAttribute("answers", answers);

        return "psy-test-attempt-details";
    }
}