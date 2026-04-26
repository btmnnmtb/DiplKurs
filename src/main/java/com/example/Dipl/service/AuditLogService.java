package com.example.Dipl.service;

import com.example.Dipl.model.Logs;
import com.example.Dipl.model.LogsAction;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.LogsActionRepository;
import com.example.Dipl.repository.LogsRepository;
import com.example.Dipl.repository.UsersRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private static final int FALLBACK_MESSAGE_LIMIT = 450;

    private final LogsActionRepository logsActionRepository;
    private final LogsRepository logsRepository;
    private final UsersRepository usersRepository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logPayload(String email, String actionName, Map<String, Object> payload) {
        try {
            Users user = null;
            if (email != null && !email.isBlank()) {
                user = usersRepository.findByEmail(email).orElse(null);
            }

            if (user == null) {
                log.warn("Audit log skipped: user not found. action={}, email={}", actionName, email);
                return;
            }

            LogsAction action = logsActionRepository.findByName(actionName)
                    .orElseGet(() -> {
                        LogsAction a = new LogsAction();
                        a.setName(actionName);
                        return logsActionRepository.save(a);
                    });

            String json = objectMapper.writeValueAsString(payload);

            Logs logEntity = new Logs();
            logEntity.setAction(action);
            logEntity.setUser(user);

            // Даже если БД пока ещё varchar(500), это не даст операции упасть
            if (json.length() > FALLBACK_MESSAGE_LIMIT) {
                json = json.substring(0, FALLBACK_MESSAGE_LIMIT - 3) + "...";
            }

            logEntity.setMessage(json);
            logsRepository.save(logEntity);

        } catch (Exception e) {
            log.error("Не удалось сохранить audit log. action={}, email={}", actionName, email, e);
        }
    }
    public void log(String actionName, String message) {
        logForEmail(null, actionName, message);
    }

    public void logForEmail(String email, String actionName, String message) {
        Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("action", actionName);
        payload.put("status", "SUCCESS");
        payload.put("message", message);
        payload.put("userEmail", email);

        logPayload(email, actionName, payload);
    }
}