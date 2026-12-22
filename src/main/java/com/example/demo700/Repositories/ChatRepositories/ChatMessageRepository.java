package com.example.demo700.Repositories.ChatRepositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo700.Model.ChatModels.ChatMessage;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {

    // Simple derived queries - property names match entity fields
    List<ChatMessage> findBySenderAndReceiver(String sender, String receiver);

    List<ChatMessage> findByReceiverAndSender(String receiver, String sender);

    List<ChatMessage> findByReceiverOrSender(String receiver, String sender);

    List<ChatMessage> findBySender(String sender);

    List<ChatMessage> findByReceiver(String receiver);

    // Latest single message between two users (native SQL, Postgres-compatible)
    @Query(value = """
            SELECT * FROM chat_message
            WHERE (sender = :userId1 AND receiver = :userId2)
               OR (sender = :userId2 AND receiver = :userId1)
            ORDER BY time_stamp DESC
            LIMIT 1
            """, nativeQuery = true)
    ChatMessage findLatestMessageBetweenUsers(@Param("userId1") String userId1,
                                              @Param("userId2") String userId2);

    // One row per conversation partner of the user - latest message per thread.
    // Uses PostgreSQL DISTINCT ON. If you are not on PostgreSQL, replace with
    // the JPQL version shown after this block.
    @Query(value = """
            SELECT DISTINCT ON (partner)
                   id, sender, receiver, content, time_stamp
            FROM (
                SELECT id, sender, receiver, content, time_stamp,
                       CASE WHEN sender = :userId THEN receiver ELSE sender END AS partner
                FROM chat_message
                WHERE sender = :userId OR receiver = :userId
            ) t
            ORDER BY partner, time_stamp DESC
            """, nativeQuery = true)
    List<ChatMessage> findAllConversationsWithLatestMessage(@Param("userId") String userId);
}
