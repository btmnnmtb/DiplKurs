package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.CreateOptionFormDto;
import com.example.Dipl.DTOModel.CreateQuestionFormDto;
import com.example.Dipl.DTOModel.CreateTestFormDto;
import com.example.Dipl.model.Test;
import com.example.Dipl.model.Test_questions;
import com.example.Dipl.repository.*;
import com.example.Dipl.model.Users;
import com.example.Dipl.service.TestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/psy/tests")
public class PsyTestController {

    private final UsersRepository usersRepository;
    private final TestRepository testRepository;
    private final TestService testService;
    private final Test_questionsRepository test_questionsRepository;
    private final Question_optionsRepository question_optionsRepository;
    private final TestAssignmentRepository testAssignmentRepository;


    @GetMapping
    public String Testpage(Authentication auth, Model model) {
        String role = null;
        String displayName = null;
        String avatarUrl = null;
        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();
        if (users != null) {
            displayName = users.getName();
            if (users.getRole_id() != null) {
                role = users.getRole_id().getRoleName() != null
                        ? users.getRole_id().getRoleName().trim()
                        : null;
            }
            if (users.getAvatarFile() != null) {
                avatarUrl = "/api/files/" + users.getAvatarFile().getId();
            }
        }
        model.addAttribute("students", usersRepository.findAllByRoleName("Студент"));
        model.addAttribute("roles", role);
        model.addAttribute("username", displayName);
        model.addAttribute("myTests",
                testRepository.findByAuthorIdOrderByCreatedAtDesc(users.getId()));
        model.addAttribute("publicTests",
                testRepository.findByVisibility_NameVisibilityAndAuthor_IdNotOrderByCreatedAtDesc("PUBLIC", users.getId()));;
        return "PsyTestPage";
    }
    @GetMapping("/new")
    public String createTestPage(Authentication auth, Model model) {
        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();
        String role = users.getRole_id() != null && users.getRole_id().getRoleName() != null
                ? users.getRole_id().getRoleName().trim()
                : null;

        model.addAttribute("roles", role);
        model.addAttribute("username", users.getName());

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new CreateTestFormDto());
        }
        model.addAttribute("students", usersRepository.findAllByRoleName("Студент"));

        return "CreateTest";
    }
    @PostMapping("/new")
    public String createTestPost(Authentication auth,
                                 @Valid @ModelAttribute("form") CreateTestFormDto form,
                                 BindingResult br,
                                 @RequestParam(required = false, name="emails") List<String> emails,
                                 Model model) {

        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();
        String role = users.getRole_id() != null && users.getRole_id().getRoleName() != null
                ? users.getRole_id().getRoleName().trim()
                : null;

        model.addAttribute("roles", role);
        model.addAttribute("username", users.getName());

        if (br.hasErrors()) {
            // ВАЖНО: чтобы список студентов не пропал при ошибках
            model.addAttribute("students", usersRepository.findAllByRoleName("Студент"));
            return "CreateTest";
        }

        Integer testId = testService.createTest(auth, form.getTitle(), form.getDescription(), form.getVisibility());

        if ("ASSIGNED".equals(form.getVisibility())) {
            testService.assignTestByEmails(auth, testId, emails); // emails может быть null
        }

        return "redirect:/psy/tests/" + testId + "/edit";
    }
    @GetMapping("/{testId}/edit")
    public String editPage(@PathVariable Integer testId, Authentication auth, Model model) {
        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();

        var test = testRepository.findById(testId).orElseThrow();
        if (!test.getAuthor().getId().equals(users.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Чужой тест");
        }

        model.addAttribute("roles", users.getRole_id() != null ? users.getRole_id().getRoleName() : null);
        model.addAttribute("username", users.getName());

        model.addAttribute("test", test);

        // формы для добавления
        model.addAttribute("qForm", new CreateQuestionFormDto());
        model.addAttribute("optForm", new CreateOptionFormDto());

        return "EditTest"; // templates/EditTest.html
    }

    @PostMapping("/{testId}/questions")
    public String addQuestion(@PathVariable Integer testId,
                              Authentication auth,
                              @Valid @ModelAttribute("qForm") CreateQuestionFormDto qForm,
                              BindingResult br,
                              Model model,
                              HttpServletRequest request) {

        boolean hx = request.getHeader("HX-Request") != null;

        if (br.hasErrors()) {
            fillEditModel(testId, auth, model, qForm, new CreateOptionFormDto(), null);
            return hx ? "EditTest :: questionsSection" : "EditTest";
        }

        if (test_questionsRepository.existsByTest_IdAndPosition(testId, qForm.getPosition())) {
            br.rejectValue("position", "duplicate", "Позиция уже занята");
            fillEditModel(testId, auth, model, qForm, new CreateOptionFormDto(), null);
            return hx ? "EditTest :: questionsSection" : "EditTest";
        }

        try {
            testService.createTestQuestion(auth, testId, qForm.getText(), qForm.getTypeName(), qForm.getPosition());
        } catch (DataIntegrityViolationException ex) {
            br.rejectValue("position", "duplicate", "Позиция уже занята");
            fillEditModel(testId, auth, model, qForm, new CreateOptionFormDto(), null);
            return hx ? "EditTest :: questionsSection" : "EditTest";
        }

        // успех: перерисовать блок
        fillEditModel(testId, auth, model, new CreateQuestionFormDto(), new CreateOptionFormDto(), null);
        return hx ? "EditTest :: questionsSection" : "redirect:/psy/tests/" + testId + "/edit";
    }

    @PostMapping("/questions/{questionId}/options")
    public String addOption(@PathVariable Integer questionId,
                            Authentication auth,
                            @Valid @ModelAttribute("optForm") CreateOptionFormDto optForm,
                            BindingResult br,
                            Model model,
                            HttpServletRequest request) {

        boolean hx = request.getHeader("HX-Request") != null;

        var q = test_questionsRepository.findById(questionId).orElseThrow();
        Integer testId = q.getTest().getId();

        if (br.hasErrors()) {
            fillEditModel(testId, auth, model, new CreateQuestionFormDto(), optForm, questionId);
            return hx ? "EditTest :: questionsSection" : "EditTest";
        }

        if (question_optionsRepository.existsByQuestion_IdAndPosition(questionId, optForm.getPosition())) {
            br.rejectValue("position", "duplicate", "Позиция уже занята");
            fillEditModel(testId, auth, model, new CreateQuestionFormDto(), optForm, questionId);
            return hx ? "EditTest :: questionsSection" : "EditTest";
        }

        try {
            testService.createTestAnswer(auth, questionId, optForm.getText(), optForm.getPosition());
        } catch (DataIntegrityViolationException ex) {
            br.rejectValue("position", "duplicate", "Позиция уже занята");
            fillEditModel(testId, auth, model, new CreateQuestionFormDto(), optForm, questionId);
            return hx ? "EditTest :: questionsSection" : "EditTest";
        }

        fillEditModel(testId, auth, model, new CreateQuestionFormDto(), new CreateOptionFormDto(), null);
        return hx ? "EditTest :: questionsSection" : "redirect:/psy/tests/" + testId + "/edit";
    }
    @PostMapping("/questions/{qid}/delete")
    public String deleteQuestion(@PathVariable Integer qid, Authentication auth) {
        Integer testId = test_questionsRepository.findById(qid).orElseThrow().getTest().getId();
        testService.deleteTestQuestion(auth, qid);
        return "redirect:/psy/tests/" + testId + "/edit";
    }

    @PostMapping("/options/{oid}/delete")
    public String deleteOption(@PathVariable Integer oid, Authentication auth) {
        Integer testId = question_optionsRepository.findById(oid).orElseThrow().getQuestion().getTest().getId();
        testService.deleteTestAnswer(auth, oid);
        return "redirect:/psy/tests/" + testId + "/edit";
    }


    @GetMapping("/{testId}/assign")
    public String assignPage(@PathVariable Integer testId, Authentication auth, Model model) {
        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();
        Test test = testRepository.findById(testId).orElseThrow();

        if (!test.getAuthor().getId().equals(users.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Чужой тест");
        }

        model.addAttribute("roles", users.getRole_id() != null ? users.getRole_id().getRoleName() : null);
        model.addAttribute("username", users.getName());
        model.addAttribute("test", test);

        var students = usersRepository.findAllByRoleName("Студент");
        model.addAttribute("students", students);

        var assigned = testAssignmentRepository.findAllByTest_Id(testId)
                .stream()
                .map(a -> a.getStudent().getId())
                .collect(java.util.stream.Collectors.toSet());
        model.addAttribute("assignedIds", assigned);

        return "AssignTest"; // templates/AssignTest.html
    }

    @PostMapping("/{testId}/assign")
    public String assignSave(@PathVariable Integer testId,
                             Authentication auth,
                             @RequestParam(required = false, name="emails") List<String> emails) {
        testService.assignTestByEmails(auth, testId, emails);
        return "redirect:/psy/tests?assigned=1";
    }
    private String renderEditPage(Integer testId,
                                  Authentication auth,
                                  Model model,
                                  CreateQuestionFormDto qForm,
                                  CreateOptionFormDto optForm,
                                  Integer optionQuestionId) {

        Users user = usersRepository.findByEmail(auth.getName()).orElseThrow();
        Test test = testRepository.findById(testId).orElseThrow();

        if (!test.getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Чужой тест");
        }

        String role = user.getRole_id() != null ? user.getRole_id().getRoleName() : null;

        model.addAttribute("roles", role);
        model.addAttribute("username", user.getName());
        model.addAttribute("test", test);

        model.addAttribute("qForm", qForm);
        model.addAttribute("optForm", optForm);

        model.addAttribute("optionQuestionId", optionQuestionId);

        return "EditTest";
    }
    private void fillEditModel(Integer testId, Authentication auth, Model model,
                               CreateQuestionFormDto qForm,
                               CreateOptionFormDto optForm,
                               Integer optionQuestionId) {

        Users users = usersRepository.findByEmail(auth.getName()).orElseThrow();
        Test test = testRepository.findById(testId).orElseThrow();

        model.addAttribute("roles", users.getRole_id() != null ? users.getRole_id().getRoleName() : null);
        model.addAttribute("username", users.getName());
        model.addAttribute("test", test);

        model.addAttribute("qForm", qForm);
        model.addAttribute("optForm", optForm);
        model.addAttribute("optionQuestionId", optionQuestionId);
    }
    @GetMapping(value="/{testId}/assigned-emails", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<String> assignedEmails(@PathVariable Integer testId, Authentication auth) {
        Users me = usersRepository.findByEmail(auth.getName()).orElseThrow();
        Test test = testRepository.findById(testId).orElseThrow();

        if (!test.getAuthor().getId().equals(me.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Чужой тест");
        }

        return testAssignmentRepository.findAllByTest_Id(testId)
                .stream()
                .map(a -> a.getStudent().getEmail())
                .toList();
    }

}