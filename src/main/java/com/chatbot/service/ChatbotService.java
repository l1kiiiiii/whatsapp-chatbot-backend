package com.chatbot.service;

import com.chatbot.dto.WhatsAppRequest;
import com.chatbot.dto.WhatsAppResponse;
import com.chatbot.entity.MessageLog;
import com.chatbot.repository.MessageLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core business logic layer for the WhatsApp chatbot.
 *
 * <p>
 * Responsibilities:
 * <ul>
 * <li>Parse and respond to incoming message text.</li>
 * <li>Persist each exchange (request + response) to the H2 database.</li>
 * </ul>
 *
 * <p>
 * Response rules (case-insensitive):
 * <ul>
 * <li>"hi" → "Hello! 👋 How can I help you today?"</li>
 * <li>"bye" → "Goodbye! 👋 Have a great day!"</li>
 * <li>anything else → "Message received. ✅ Our team will get back to you
 * shortly."</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatbotService {

    private final MessageLogRepository messageLogRepository;

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Main entry point called by the webhook controller.
     *
     * <ol>
     * <li>Generates an appropriate reply for the incoming text.</li>
     * <li>Persists the full exchange to the database.</li>
     * <li>Returns the response DTO to the controller.</li>
     * </ol>
     *
     * @param request the deserialized incoming WhatsApp payload
     * @return a {@link WhatsAppResponse} containing the chatbot reply
     */
    @Transactional
    public WhatsAppResponse handleIncomingMessage(WhatsAppRequest request) {
        log.debug("Received message from [{}]: \"{}\"", request.getSender(), request.getText());

        String replyText = generateReply(request.getText());

        persistMessage(request.getSender(), request.getText(), replyText);

        log.debug("Responding to [{}] with: \"{}\"", request.getSender(), replyText);

        return WhatsAppResponse.builder()
                .recipient(request.getSender())
                .text(replyText)
                .build();
    }

    // ── Private Helpers ────────────────────────────────────────────────────────

    /**
     * Determines the chatbot reply based on the incoming message text.
     * Matching is case-insensitive and trims surrounding whitespace.
     *
     * @param incomingText raw text from the WhatsApp user
     * @return the reply string
     */
    private String generateReply(String incomingText) {
        if (incomingText == null || incomingText.isBlank()) {
            return "Message received. ✅ Please send some text so I can assist you!";
        }

        // Trim and normalise for comparison
        String normalised = incomingText.trim().toLowerCase();

        return switch (normalised) {
            case "hi", "hello", "hey" ->
                "Hello! 👋 How can I help you today?";
            case "bye", "goodbye", "see you" ->
                "Goodbye! 👋 Have a great day!";
            case "help" ->
                "🆘 Here's what I can do:\n• Say *Hi* to greet me\n• Say *Bye* to sign off\n• Ask anything and I'll acknowledge it!";
            default ->
                "Message received. ✅ Our team will get back to you shortly.";
        };
    }

    /**
     * Saves the request/response pair as a single {@link MessageLog} record.
     *
     * @param sender         the sender identifier
     * @param messageContent the original incoming text
     * @param responseSent   the reply that was generated
     */
    @SuppressWarnings("null")
    private void persistMessage(String sender, String messageContent, String responseSent) {
        MessageLog log = MessageLog.builder()
                .sender(sender)
                .messageContent(messageContent)
                .responseSent(responseSent)
                .build();

        messageLogRepository.save(log);
        ChatbotService.log.debug("Persisted MessageLog for sender [{}]", sender);
    }
}
