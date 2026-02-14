package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class LoginPage {
    @GetMapping("/LoginPage")
    public String loginPage(Model model , Authentication authentication) {
        return "LoginPage";
    }
}