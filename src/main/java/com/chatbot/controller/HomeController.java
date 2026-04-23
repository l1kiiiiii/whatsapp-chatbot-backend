package com.chatbot.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller for the root path to provide a helpful landing message.
 */
@RestController
public class HomeController {

    @GetMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> home() {
        return ResponseEntity.ok(Map.of(
            "status", "Online",
            "message", "WhatsApp Chatbot Backend is running!",
            "endpoints", Map.of(
                "GET /webhook", "Health check for the webhook",
                "POST /webhook", "Endpoint to process incoming messages"
            ),
            "instructions", "Use POST /webhook with a JSON body containing 'sender' and 'text' to interact with the chatbot."
        ));
    }
}
