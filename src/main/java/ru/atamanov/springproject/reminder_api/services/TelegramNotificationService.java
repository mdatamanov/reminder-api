package ru.atamanov.springproject.reminder_api.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;

@Service
public class TelegramNotificationService {

    @Value("${telegram.bot.token}")
    private String BOT_TOKEN;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Long findChatIdByUsername(String telegramUsername) {
        try {
            String url = "https://api.telegram.org/bot" + BOT_TOKEN + "/getUpdates";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.get("ok").asBoolean()) {
                JsonNode updates = root.get("result");

                for (JsonNode update : updates) {
                    if (update.has("message")) {
                        JsonNode message = update.get("message");
                        if (message.has("from")) {
                            JsonNode from = message.get("from");
                            if (from.has("username")) {
                                String username = from.get("username").asText();
                                if (username.equalsIgnoreCase(telegramUsername.replace("@", ""))) {
                                    return message.get("chat").get("id").asLong();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void sendToUsername(String telegramUsername, String messageText) {
        try {
            Long chatId = findChatIdByUsername(telegramUsername);

            if (chatId == null) {
                System.out.println("Пользователь @" + telegramUsername + " не найден");
                return;
            }
            String url = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("chat_id", chatId);
            requestBody.put("text", messageText);

            restTemplate.postForEntity(url, requestBody, String.class);

            System.out.println("Сообщение отправлено пользователю @" + telegramUsername);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}