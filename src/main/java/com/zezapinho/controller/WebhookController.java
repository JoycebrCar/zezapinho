package com.zezapinho.controller;

import com.zezapinho.model.WhatsAppMessage;
import com.zezapinho.service.WhatsAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook")
public class WebhookController {

    private final WhatsAppService whatsAppService;

    public WebhookController(WhatsAppService whatsAppService) {
        this.whatsAppService = whatsAppService;
    }

    /**
     * Validação do webhook (GET)
     * WhatsApp envia uma requisição GET para validar o webhook
     */
    @GetMapping
    public ResponseEntity<String> validateWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.challenge") String challenge,
            @RequestParam("hub.verify_token") String token) {

        log.info("Validação de webhook recebida");

        if ("subscribe".equals(mode) && whatsAppService.validateWebhookToken(token)) {
            log.info("Webhook validado com sucesso");
            return ResponseEntity.ok(challenge);
        }

        log.error("Falha na validação do webhook");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token inválido");
    }

    /**
     * Recebimento de mensagens (POST)
     * WhatsApp envia as mensagens recebidas aqui
     */
    @PostMapping
    public ResponseEntity<String> receiveMessage(@RequestBody WhatsAppMessage message) {
        log.info("Mensagem recebida do WhatsApp");

        try {
            whatsAppService.processMessage(message);
            return ResponseEntity.ok("{\"status\":\"ok\"}");
        } catch (Exception e) {
            log.error("Erro ao processar mensagem", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"Erro ao processar mensagem\"}");
        }
    }
}
