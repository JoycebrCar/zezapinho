package com.zezapinho.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zezapinho.config.WhatsAppConfig;
import com.zezapinho.model.WhatsAppMessage;
import com.zezapinho.model.WhatsAppResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class WhatsAppService {

    private final WhatsAppConfig whatsAppConfig;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public WhatsAppService(WhatsAppConfig whatsAppConfig, WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.whatsAppConfig = whatsAppConfig;
        this.webClient = webClientBuilder.baseUrl(whatsAppConfig.getApiUrl()).build();
        this.objectMapper = objectMapper;
    }

    /**
     * Processa mensagens recebidas do WhatsApp
     */
    public void processMessage(WhatsAppMessage message) {
        if (message.getEntry() == null || message.getEntry().isEmpty()) {
            return;
        }

        message.getEntry().forEach(entry -> {
            if (entry.getChanges() != null) {
                entry.getChanges().forEach(change -> {
                    WhatsAppMessage.Value value = change.getValue();
                    if (value.getMessages() != null && !value.getMessages().isEmpty()) {
                        value.getMessages().forEach(msg -> handleIncomingMessage(msg, value.getPhoneNumberId()));
                    }
                });
            }
        });
    }

    /**
     * Manipula mensagem recebida e envia resposta automática
     */
    private void handleIncomingMessage(WhatsAppMessage.Message message, String phoneNumberId) {
        String senderNumber = message.getFrom();
        String receivedText = message.getText().getBody();

        log.info("Mensagem recebida de: {} | Conteúdo: {}", senderNumber, receivedText);

        // Gerar resposta automática
        String responseText = generateAutoResponse(receivedText);

        // Enviar resposta
        sendMessage(senderNumber, responseText, phoneNumberId);
    }

    /**
     * Gera resposta automática baseada na mensagem recebida
     */
    private String generateAutoResponse(String receivedMessage) {
        String lowerMessage = receivedMessage.toLowerCase().trim();

        // Exemplos de respostas automáticas
        if (lowerMessage.contains("oi") || lowerMessage.contains("olá")) {
            return "Olá! 👋 Bem-vindo ao Zezapinho! Como posso ajudar?";
        } else if (lowerMessage.contains("ajuda")) {
            return "Posso ajudar com informações. Digite:\n- OI: para saudação\n- AJUDA: para ver opções\n- SUPORTE: para falar com um atendente";
        } else if (lowerMessage.contains("suporte")) {
            return "Você será transferido para um atendente em breve. Aguarde! ⏳";
        } else if (lowerMessage.contains("obrigado")) {
            return "De nada! 😊 Estou sempre aqui para ajudar!";
        } else {
            return "Recebi sua mensagem: \"" + receivedMessage + "\"\n\nDigite AJUDA para ver como posso ajudar!";
        }
    }

    /**
     * Envia mensagem de texto para um número no WhatsApp
     */
    public void sendMessage(String toNumber, String messageText, String phoneNumberId) {
        WhatsAppResponse response = new WhatsAppResponse();
        response.setTo(toNumber);
        response.setText(new WhatsAppResponse.TextContent(messageText));

        try {
            String endpoint = String.format("/%s/messages", phoneNumberId);

            webClient.post()
                    .uri(endpoint)
                    .header("Authorization", "Bearer " + whatsAppConfig.getApiToken())
                    .header("Content-Type", "application/json")
                    .bodyValue(response)
                    .retrieve()
                    .toBodilessEntity()
                    .doOnSuccess(res -> log.info("Mensagem enviada para: {}", toNumber))
                    .doOnError(err -> log.error("Erro ao enviar mensagem para: {}", toNumber, err))
                    .subscribe();
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem", e);
        }
    }

    /**
     * Valida o webhook token
     */
    public boolean validateWebhookToken(String token) {
        return token != null && token.equals(whatsAppConfig.getWebhookVerifyToken());
    }
}