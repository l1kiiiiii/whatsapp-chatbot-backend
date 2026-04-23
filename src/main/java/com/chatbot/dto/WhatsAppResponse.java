package com.chatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * DTO that represents the JSON body returned by the /webhook endpoint.
 *
 * Example response:
 * <pre>
 * {
 *   "recipient": "+1234567890",
 *   "text":      "Hello! 👋"
 * }
 * </pre>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class WhatsAppResponse {

    /**
     * The original sender — now acting as the recipient of the reply.
     */
    @JsonProperty("recipient")
    private String recipient;

    /**
     * The chatbot's reply text.
     */
    @JsonProperty("text")
    private String text;
}
