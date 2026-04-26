package com.example.Dipl.Config;

import com.example.Dipl.service.AuditLogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RoleBasedSuccessHandler implements AuthenticationSuccessHandler {

    private final AuditLogService auditLogService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String email = authentication.getName();

        auditLogService.logForEmail(
                email,
                "LOGIN",
                "Пользователь вошёл в систему: " + email
        );

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_Администратор"));
        boolean isPsy = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_Психолог"));

        if (isAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin");
        }
        else if (isPsy){
            response.sendRedirect(request.getContextPath() + "/psyMainPage");
        }
        else {
            response.sendRedirect(request.getContextPath() + "/MainPage");
        }
    }
}