package com.example.Dipl.service;


import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final UsersRepository usersRepository;
    private final VisibilityRepository visibilityRepository;
    private final Question_typeRepository  question_typeRepository;
    private final Test_questionsRepository test_questionsRepository;
    private final Question_optionsRepository question_optionsRepository;
    private final TestAssignmentRepository testAssignmentRepository;

    public Integer createTest(Authentication authentication,
                              String title,
                              String description,
                              String visibilityName) {

        String email = authentication.getName();

        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Visibility visibility = visibilityRepository.findByNameVisibility(visibilityName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверная видимость теста: " + visibilityName));

        Test test = new Test();
        test.setAuthor(user);
        test.setTitle(title);
        test.setDescription(description);
        test.setVisibility(visibility);
        test.setCreatedAt(LocalDateTime.now());

        return testRepository.save(test).getId();
    }
    public void deleteTest(Authentication auth, Integer testId){
        String email = auth.getName();
        Users users = usersRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));
        if (!test.getAuthor().getId().equals(users.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя удалить чужой тест");
        }
        testRepository.delete(test);

    }
    public Integer createTestQuestion(Authentication auth,
                                      Integer testId,
                                      String questionText,
                                      String questionTypeName,
                                      Integer position) {

        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));

        if (!test.getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя редактировать чужой тест");
        }

        QuestionType type = question_typeRepository.findByName(questionTypeName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Неверный тип вопроса: " + questionTypeName));

        Test_questions q = new Test_questions();
        q.setTest(test);
        q.setType(type);
        q.setPosition(position);
        q.setText(questionText);

        return test_questionsRepository.save(q).getId();
    }
    public void deleteTestQuestion(Authentication auth, Integer questionId) {
        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Test_questions q = test_questionsRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос не найден"));

        if (!q.getTest().getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя удалять вопросы чужого теста");
        }

        test_questionsRepository.delete(q);
    }
    public void createTestAnswer(Authentication auth, Integer questionId, String answerText, Integer position) {

        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Test_questions q = test_questionsRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос не найден"));

        // проверка автора
        if (!q.getTest().getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя редактировать ответы чужого теста");
        }

        String typeName = q.getType().getName();
        if (!"Один вариант ответа".equals(typeName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Варианты ответов можно добавлять только к типу 'Один вариант ответа'");
        }

        if (question_optionsRepository.existsByQuestion_IdAndPosition(questionId, position)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Позиция варианта уже занята: " + position);
        }

        Question_options opt = new Question_options();
        opt.setQuestion(q);
        opt.setText(answerText);
        opt.setPosition(position);

        question_optionsRepository.save(opt);
    }
    public void deleteTestAnswer(Authentication auth, Integer answerId) {

        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Question_options opt = question_optionsRepository.findById(answerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ответ не найден"));

        if (!opt.getQuestion().getTest().getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя удалять ответы чужого теста");
        }

        question_optionsRepository.delete(opt);
    }

    @Transactional
    public void assignTestByEmails(Authentication auth, Integer testId, List<String> emails) {
        Users psy = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));

        if (!test.getAuthor().getId().equals(psy.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Чужой тест");
        }

        if (emails == null || emails.isEmpty()) {
            return;
        }

        for (String email : emails) {
            if (email == null || email.trim().isEmpty()) continue;

            String normalizedEmail = email.trim();

            Users student = usersRepository.findByEmail(normalizedEmail)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Студент не найден: " + normalizedEmail));

            boolean alreadyAssigned = testAssignmentRepository
                    .existsByTest_IdAndStudent_Id(testId, student.getId());

            if (alreadyAssigned) {
                continue;
            }

            TestAssignment a = new TestAssignment();
            a.setTest(test);
            a.setStudent(student);
            a.setAssignedAt(LocalDateTime.now());

            testAssignmentRepository.save(a);
        }
    }




}