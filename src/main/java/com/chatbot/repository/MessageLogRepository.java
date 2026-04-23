package com.chatbot.repository;

import com.chatbot.entity.MessageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for {@link MessageLog}.
 *
 * Spring auto-generates all standard CRUD implementations at startup.
 * Custom query methods are declared as method signatures following the
 * Spring Data naming convention — no SQL needed.
 */
@Repository
public interface MessageLogRepository extends JpaRepository<MessageLog, Long> {

    /**
     * Fetch all logs for a specific sender, ordered by newest first.
     *
     * @param sender the sender identifier to filter by
     * @return ordered list of message logs
     */
    List<MessageLog> findBySenderOrderByTimestampDesc(String sender);

    /**
     * Fetch all logs created after a given point in time.
     * Useful for audit queries and dashboards.
     *
     * @param since the lower-bound timestamp (exclusive)
     * @return list of recent message logs
     */
    List<MessageLog> findByTimestampAfter(LocalDateTime since);
}
