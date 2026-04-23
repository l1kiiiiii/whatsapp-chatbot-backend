package com.chatbot.controller;

import com.chatbot.dto.WhatsAppRequest;
import com.chatbot.dto.WhatsAppResponse;
import com.chatbot.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller that exposes the WhatsApp webhook endpoint.
 *
 * <p>Endpoint: {@code POST /webhook}
 *
 * <p>This controller is intentionally thin — it handles only HTTP
 * concerns (deserialization, HTTP response codes) and delegates all
 * business logic to {@link ChatbotService}.
 */
@Slf4j
@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class WebhookController {

    private final ChatbotService chatbotService;

    // ── Webhook Endpoint ──────────────────────────────────────────────────────

    /**
     * Receives an incoming WhatsApp message simulation, processes it,
     * and returns the chatbot's reply.
     *
     * <p>Example request body:
     * <pre>
     * {
     *   "sender": "+1234567890",
     *   "text":   "Hi"
     * }
     * </pre>
     *
     * <p>Example response body (HTTP 200):
     * <pre>
     * {
     *   "recipient": "+1234567890",
     *   "text":      "Hello! 👋 How can I help you today?"
     * }
     * </pre>
     *
     * @param request the deserialized incoming WhatsApp payload
     * @return {@code 200 OK} with the chatbot reply, or {@code 400 Bad Request}
     *         if the body is missing/malformed
     */
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<WhatsAppResponse> receiveMessage(@RequestBody WhatsAppRequest request) {
        log.info("POST /webhook — incoming message from sender: {}", request.getSender());

        WhatsAppResponse response = chatbotService.handleIncomingMessage(request);

        log.info("POST /webhook — response dispatched to: {}", response.getRecipient());
        return ResponseEntity.ok(response);
    }

    // ── Health-check / Verification endpoint ─────────────────────────────────

    /**
     * Simple GET endpoint for webhook verification (common in WhatsApp APIs).
     * Returns a plain 200 OK, confirming the server is alive.
     *
     * @return {@code 200 OK} with a status message
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> verifyWebhook() {
        log.info("GET /webhook — health check");
        return ResponseEntity.ok("{\"status\":\"Chatbot webhook is active\"}");
    }
}
