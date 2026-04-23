package com.chatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * DTO that maps the incoming JSON body sent to the /webhook endpoint.
 *
 * Expected JSON shape:
 * <pre>
 * {
 *   "sender": "+1234567890",
 *   "text":   "Hi"
 * }
 * </pre>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class WhatsAppRequest {

    /**
     * Identifies who sent the message (phone number, username, etc.).
     */
    @JsonProperty("sender")
    private String sender;

    /**
     * The raw text content of the WhatsApp message.
     */
    @JsonProperty("text")
    private String text;
}
