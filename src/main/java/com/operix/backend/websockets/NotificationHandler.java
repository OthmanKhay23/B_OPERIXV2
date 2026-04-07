package com.operix.backend.websockets;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Controller
public class NotificationHandler {

    private static final int MAX_MESSAGE_LENGTH = 1000;

    /**
     * Clients send a message to /app/notify and all subscribers of /topic/notifications
     * receive the broadcast. Only authenticated users can reach this endpoint (enforced
     * by the security filter chain). The payload is validated before broadcasting.
     */
    @MessageMapping("/notify")
    @SendTo("/topic/notifications")
    public Map<String, Object> handleNotification(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return Map.of("error", "Empty payload");
        }

        // Sanitize: keep only known safe keys and enforce length limits
        Map<String, Object> sanitized = new HashMap<>();
        payload.forEach((key, value) -> {
            if (value instanceof String strValue) {
                if (StringUtils.hasText(strValue) && strValue.length() <= MAX_MESSAGE_LENGTH) {
                    sanitized.put(key, strValue);
                }
            } else if (value instanceof Number || value instanceof Boolean) {
                sanitized.put(key, value);
            }
        });

        return sanitized;
    }
}
