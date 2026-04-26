package com.example.Dipl.service;

import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class TestPassingService {

    private final TestRepository testRepository;
    private final TestAttemptsRepository attemptsRepository;
    private final AttemptAnswerRepository answerRepository;
    private final TestAssignmentRepository assignmentRepository;
    private final Question_optionsRepository optionsRepository;

    public Test_attempts startAttempt(Integer testId, Users student) {
        Test test = testRepository.findById(testId).orElseThrow();

        String vis = test.getVisibility() != null ? test.getVisibility().getNameVisibility() : null;

        boolean allowed =
                "PUBLIC".equals(vis) ||
                        ("ASSIGNED".equals(vis) && assignmentRepository.existsByTest_IdAndStudent_Id(testId, student.getId()));

        if (!allowed) throw new IllegalStateException("Тест недоступен студенту");

        var existing = attemptsRepository
                .findFirstByStudent_IdAndTest_IdAndFinishedAtIsNullOrderByStartedAtDesc(student.getId(), testId);
        if (existing.isPresent()) return existing.get();

        Test_attempts a = new Test_attempts();
        a.setTest(test);
        a.setStudent(student);
        a.setStartedAt(LocalDateTime.now());
        a.setFinishedAt(null);
        a.setTotalScore(null);

        return attemptsRepository.save(a);
    }

    public Test_questions getCurrentQuestion(Integer attemptId) {
        Test_attempts attempt = attemptsRepository.findById(attemptId).orElseThrow();

        for (var q : attempt.getTest().getQuestions()) {
            if (!answerRepository.existsByAttempt_IdAndQuestion_Id(attemptId, q.getId())) {
                return q;
            }
        }
        return null;
    }

    public void saveAnswer(Integer attemptId,
                           Integer questionId,
                           Integer selectedOptionId,
                           String freeText,
                           Integer numberValue) {

        Test_attempts attempt = attemptsRepository.findById(attemptId).orElseThrow();

        if (attempt.getFinishedAt() != null) {
            return; // уже завершён
        }

        Test_questions q = attempt.getTest().getQuestions().stream()
                .filter(x -> x.getId().equals(questionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Вопрос не принадлежит тесту"));

        Attempt_answers ans = answerRepository.findByAttempt_IdAndQuestion_Id(attemptId, questionId)
                .orElseGet(Attempt_answers::new);

        if (ans.getId() == null) {
            ans.setAttempt(attempt);
            ans.setQuestion(q);
        }


        ans.setSelectedOption(null);
        ans.setFreeTextAnswer(null);
        ans.setScaleValue(null);

        String typeName = q.getType() != null ? q.getType().getName() : "";

        if ("Один вариант ответа".equals(typeName)) {
            if (selectedOptionId == null) throw new IllegalArgumentException("Не выбран вариант ответа");
            Question_options opt = optionsRepository.findById(selectedOptionId).orElseThrow();
            ans.setSelectedOption(opt);

        } else if ("Свой ответ".equals(typeName)) {
            ans.setFreeTextAnswer(freeText != null ? freeText.trim() : null);

        } else if ("Числовой ответ".equals(typeName)) {
            if (numberValue != null && (numberValue < 0 || numberValue > 10))
                throw new IllegalArgumentException("Числовой ответ должен быть 0..10");
            ans.setScaleValue(numberValue);

        } else {
            throw new IllegalStateException("Неизвестный тип вопроса: " + typeName);
        }

        answerRepository.save(ans);

        // если вопросов больше нет — закрываем попытку и считаем total_score
        if (getCurrentQuestion(attemptId) == null) {
            finishAttempt(attemptId);
        }
    }

    public void finishAttempt(Integer attemptId) {
        Test_attempts attempt = attemptsRepository.findById(attemptId).orElseThrow();
        if (attempt.getFinishedAt() != null) return;

        BigDecimal total = BigDecimal.ZERO;

        for (Attempt_answers a : answerRepository.findByAttempt_Id(attemptId)) {
            if (a.getSelectedOption() != null && a.getSelectedOption().getValue() != null) {
                total = total.add(a.getSelectedOption().getValue());
            } else if (a.getScaleValue() != null) {
                total = total.add(BigDecimal.valueOf(a.getScaleValue()));
            }
        }

        attempt.setTotalScore(total);
        attempt.setFinishedAt(LocalDateTime.now());
        attemptsRepository.save(attempt);
    }
}