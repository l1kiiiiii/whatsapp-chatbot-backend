package com.chatbot.controller;

import com.chatbot.entity.MessageLog;
import com.chatbot.repository.MessageLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * A simple controller to view logs without needing the H2 console.
 */
@RestController
@RequiredArgsConstructor
public class LogController {

    private final MessageLogRepository repository;

    @GetMapping("/logs")
    public List<MessageLog> getLogs() {
        return repository.findAll();
    }
}
