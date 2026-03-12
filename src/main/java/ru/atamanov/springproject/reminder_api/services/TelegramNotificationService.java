package ru.atamanov.springproject.reminder_api.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    @Value("${telegram.api.base-url}")
    private String BASE_URL;

    @Value("${telegram.api.methods.get-updates}")
    private String GET_UPDATES;

    @Value("${telegram.api.methods.send-message}")
    private String SEND_MESSAGE;

    private static final Logger log = LoggerFactory.getLogger(TelegramNotificationService.class);

    private static final String FIELD_OK = "ok";
    private static final String FIELD_RESULT = "result";
    private static final String FIELD_MESSAGE = "message";
    private static final String FIELD_FROM = "from";
    private static final String FIELD_USERNAME = "username";
    private static final String FIELD_CHAT = "chat";
    private static final String FIELD_ID = "id";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Long findChatIdByUsername(String telegramUsername) {
        try {
            String url = BASE_URL + BOT_TOKEN + GET_UPDATES;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.get(FIELD_OK).asBoolean()) {
                JsonNode updates = root.get(FIELD_RESULT);

                for (JsonNode update : updates) {
                    if (update.has(FIELD_MESSAGE)) {
                        JsonNode message = update.get(FIELD_MESSAGE);
                        if (message.has(FIELD_FROM)) {
                            JsonNode from = message.get(FIELD_FROM);
                            if (from.has(FIELD_USERNAME)) {
                                String username = from.get(FIELD_USERNAME).asText();
                                if (username.equalsIgnoreCase(telegramUsername.replace("@", ""))) {
                                    return message.get(FIELD_CHAT).get(FIELD_ID).asLong();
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
            String url = BASE_URL + BOT_TOKEN + SEND_MESSAGE;

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("chat_id", chatId);
            requestBody.put("text", messageText);

            restTemplate.postForEntity(url, requestBody, String.class);

            log.info("Сообщение отправлено пользователю @{}", telegramUsername);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}