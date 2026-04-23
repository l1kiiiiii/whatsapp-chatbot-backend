package com.chatbot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * JPA Entity that maps to the `message_log` table in H2.
 * Every incoming WhatsApp webhook request is persisted here
 * alongside the response that was generated.
 */
@Entity
@Table(name = "message_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MessageLog {

    /** Auto-incremented surrogate primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Phone number / display name of the sender.
     * Stored as a VARCHAR(255) by default.
     */
    @Column(nullable = false)
    private String sender;

    /**
     * Raw text content of the incoming message.
     * Using TEXT column type to allow longer messages.
     */
    @Column(name = "message_content", nullable = false, columnDefinition = "TEXT")
    private String messageContent;

    /**
     * The reply that the chatbot sent back to the caller.
     * Also TEXT to accommodate future longer responses.
     */
    @Column(name = "response_sent", nullable = false, columnDefinition = "TEXT")
    private String responseSent;

    /**
     * Timestamp automatically set by Hibernate on INSERT.
     * Never updated after creation.
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;
}
