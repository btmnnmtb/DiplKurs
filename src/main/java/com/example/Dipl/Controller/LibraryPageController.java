package com.example.Dipl.Controller;

import com.example.Dipl.model.PsyLibrary;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.PsyLibraryRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.PsyLibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/library")
public class LibraryPageController {

    private final PsyLibraryRepository libraryRepo;
    private final UsersRepository usersRepository;
    private final PsyLibraryService psyLibraryService;
    private final PsyLibraryRepository psyLibraryRepository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;
    @GetMapping
    public String list(Model model, Authentication authentication,
                       @RequestParam(required = false) String complaintOk,
                       @RequestParam(required = false) String complaintError) {

        fillHeader(model, authentication);

        model.addAttribute("complaintOk", complaintOk);
        model.addAttribute("complaintError", complaintError);

        String role = (String) model.getAttribute("roles");
        boolean isAdmin = "Администратор".equalsIgnoreCase(role) || "Админ".equalsIgnoreCase(role);
        model.addAttribute("isAdmin", isAdmin);

        String currentEmail = null;
        Users user = null;

        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            currentEmail = authentication.getName();
            model.addAttribute("currentEmail", currentEmail);

            user = usersRepository.findByEmail(currentEmail).orElse(null);
        }

        List<PsyLibrary> posts;

        if (isAdmin) {
            posts = psyLibraryRepository.findAllForAdmin(); // с жалобами + авторами
        } else if ("Психолог".equalsIgnoreCase(role) && user != null) {
            posts = libraryRepo.findAllByUser_IdOrderByCreatedAtDesc(user.getId());
        } else {
            posts = libraryRepo.findAllByOrderByCreatedAtDesc();
        }

        model.addAttribute("posts", posts);
        return "library";
    }




    @GetMapping("/new")
    public String createPage(Model model, Authentication authentication) {
        fillHeader(model, authentication);


        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            Users user = usersRepository.findByEmail(authentication.getName()).orElse(null);
            if (user != null) {
                model.addAttribute("userId", user.getId()); // <- подставь правильное имя id поля
            }
        }

        return "PsyLibraryCreate"; // templates/PsyLibraryCreate.html
    }

    private void fillHeader(Model model, Authentication authentication) {
        String role = "Гость";
        String displayName = null;
        String avatarUrl = null;

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();
            Users user = usersRepository.findByEmail(email).orElse(null);

            if (user != null) {
                displayName = user.getName();
                if (user.getRole_id() != null) {
                    role = user.getRole_id().getRoleName().trim();
                }
                if (user.getAvatarFile() != null) {
                    avatarUrl = "/api/files/" + user.getAvatarFile().getId();
                }
            }
        }

        boolean isStudent = "Студент".equals(role);

        model.addAttribute("roles", role);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("isStudent", isStudent);
    }
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, Authentication auth) {

        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        String role = user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "";

        boolean isAdmin = "Администратор".equalsIgnoreCase(role) || "Админ".equalsIgnoreCase(role);

        if (isAdmin) {
            psyLibraryService.deletePostAsAdmin(id, Path.of(uploadDir));
            return "redirect:/library";
        }

        if (!"Психолог".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет прав");
        }


        psyLibraryService.deletePost(id, user.getId(), Path.of(uploadDir));
        return "redirect:/library";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model, Authentication authentication) {
        fillHeader(model, authentication);

        Users user = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        String role = user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "";
        boolean isAdmin = "Администратор".equalsIgnoreCase(role) || "Админ".equalsIgnoreCase(role);

        PsyLibrary post = isAdmin
                ? libraryRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"))
                : libraryRepo.findByIdAndUser_Id(id, user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        var dto = new com.example.Dipl.DTOModel.EditLibraryPostDto();
        dto.setTitle(post.getTitle());
        dto.setText(post.getLibraryText());
        dto.setUrl(post.getExternalUrl());
        dto.setContentType(post.getContentType().getName());

        model.addAttribute("post", post);
        model.addAttribute("form", dto);
        return "PsyLibraryEdit";
    }



    @PostMapping(value="/edit/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String edit(@PathVariable Integer id,
                       Authentication auth,
                       @ModelAttribute("form") @jakarta.validation.Valid com.example.Dipl.DTOModel.EditLibraryPostDto form,
                       org.springframework.validation.BindingResult br,
                       @RequestParam(value="file", required=false) MultipartFile file,
                       Model model) {

        fillHeader(model, auth);

        Users current = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        String role = current.getRole_id() != null ? current.getRole_id().getRoleName().trim() : "";
        boolean isAdmin = "Администратор".equalsIgnoreCase(role) || "Админ".equalsIgnoreCase(role);

        PsyLibrary post = isAdmin
                ? libraryRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"))
                : libraryRepo.findByIdAndUser_Id(id, current.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        // владелец публикации (для админа это важно)
        Integer ownerId = post.getUser().getId();
        Integer userIdForUpdate = isAdmin ? ownerId : current.getId();

        String type = post.getContentType().getName();

        if ("Текст".equalsIgnoreCase(type)) {
            if (form.getText() == null || form.getText().trim().isEmpty()) {
                br.rejectValue("text", "text.empty", "Текст не должен быть пустым");
            }
        }

        if ("Ссылка".equalsIgnoreCase(type)) {
            if (form.getUrl() == null || form.getUrl().trim().isEmpty()) {
                br.rejectValue("url", "url.empty", "Ссылка обязательна");
            } else if (!isValidHttpUrl(form.getUrl())) {
                br.rejectValue("url", "url.invalid", "Ссылка должна начинаться с http:// или https://");
            }
        }

        if ("PDF".equalsIgnoreCase(type)) {
            if (file != null && !file.isEmpty()) {
                // размер (например 15 МБ)
                long max = 15L * 1024 * 1024;
                if (file.getSize() > max) {
                    br.reject("file.tooLarge", "PDF слишком большой (максимум 15MB)");
                }
                // тип/расширение
                String ct = file.getContentType();
                if (ct == null || !ct.equalsIgnoreCase("application/pdf")) {
                    br.reject("file.badType", "Можно загрузить только PDF");
                }
            }
        }

        if (br.hasErrors()) {
            model.addAttribute("post", post); // чтобы в шаблоне работали post.*
            return "PsyLibraryEdit";
        }

        Path root = Path.of(uploadDir).toAbsolutePath().normalize();

        if ("PDF".equalsIgnoreCase(type)) {
            psyLibraryService.updatePdfPost(id, userIdForUpdate, form.getTitle(), file, root);
        } else if ("Текст".equalsIgnoreCase(type)) {
            psyLibraryService.updateTextPost(id, userIdForUpdate, form.getTitle(), form.getText().trim());
        } else if ("Ссылка".equalsIgnoreCase(type)) {
            psyLibraryService.updateLinkPost(id, userIdForUpdate, form.getTitle(), form.getUrl().trim());
        } else {
            psyLibraryService.updateTitle(id, userIdForUpdate, form.getTitle());
        }

        return "redirect:/library";
    }

    private boolean isValidHttpUrl(String url) {
        String u = url.trim().toLowerCase();
        return u.startsWith("http://") || u.startsWith("https://");
    }





}
