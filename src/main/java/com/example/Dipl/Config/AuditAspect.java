package com.example.Dipl.Config;

import com.example.Dipl.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.CodeSignature;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.file.Path;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Aspect
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @Around("@annotation(audit)")
    public Object around(ProceedingJoinPoint pjp, Audit audit) throws Throwable {
        OffsetDateTime startedAt = OffsetDateTime.now();
        String email = resolveCurrentEmail();
        String actionName = audit.action().name();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("ts", startedAt.toString());
        payload.put("action", actionName);
        payload.put("status", "STARTED");
        payload.put("userEmail", email);

        Map<String, Object> target = new LinkedHashMap<>();
        target.put("class", pjp.getTarget().getClass().getSimpleName());
        target.put("method", pjp.getSignature().getName());
        payload.put("target", target);

        payload.put("params", extractNamedParams(pjp));
        putRequestMeta(payload);

        try {
            Object result = pjp.proceed();

            payload.put("status", "SUCCESS");
            payload.put("durationMs", Duration.between(startedAt, OffsetDateTime.now()).toMillis());

            auditLogService.logPayload(email, actionName, payload);
            return result;

        } catch (Throwable ex) {
            payload.put("status", "ERROR");
            payload.put("durationMs", Duration.between(startedAt, OffsetDateTime.now()).toMillis());

            Map<String, Object> error = new LinkedHashMap<>();
            error.put("type", ex.getClass().getSimpleName());
            error.put("message", abbreviate(ex.getMessage(), 300));
            payload.put("error", error);

            auditLogService.logPayload(email, actionName, payload);
            throw ex;
        }
    }

    private String resolveCurrentEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        if (!authentication.isAuthenticated()) {
            return null;
        }
        if (authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        String name = authentication.getName();
        return (name == null || name.isBlank()) ? null : name;
    }

    private Map<String, Object> extractNamedParams(ProceedingJoinPoint pjp) {
        CodeSignature cs = (CodeSignature) pjp.getSignature();
        String[] names = cs.getParameterNames();
        Object[] values = pjp.getArgs();

        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < names.length; i++) {
            result.put(names[i], sanitizeValue(values[i]));
        }
        return result;
    }

    private Object sanitizeValue(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof String s) {
            return abbreviate(s, 200);
        }

        if (value instanceof Number || value instanceof Boolean || value instanceof Enum<?>) {
            return value;
        }

        if (value instanceof MultipartFile file) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", "MultipartFile");
            m.put("originalFilename", abbreviate(file.getOriginalFilename(), 120));
            m.put("size", file.getSize());
            m.put("empty", file.isEmpty());
            return m;
        }

        if (value instanceof Path path) {
            return abbreviate(path.toString(), 200);
        }

        if (value instanceof Collection<?> collection) {
            return "Collection(size=" + collection.size() + ")";
        }

        if (value.getClass().isArray()) {
            return "Array(type=" + value.getClass().getComponentType().getSimpleName() + ")";
        }

        String className = value.getClass().getSimpleName();
        String text = abbreviate(String.valueOf(value), 200);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", className);
        m.put("value", text);
        return m;
    }

    private void putRequestMeta(Map<String, Object> payload) {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes sra) {
            HttpServletRequest req = sra.getRequest();

            Map<String, Object> request = new LinkedHashMap<>();
            request.put("method", req.getMethod());
            request.put("path", req.getRequestURI());
            request.put("ip", req.getRemoteAddr());
            request.put("userAgent", abbreviate(req.getHeader("User-Agent"), 200));

            payload.put("request", request);
        }
    }

    private String abbreviate(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen - 3) + "...";
    }
}