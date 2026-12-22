package com.example.demo700.Repositories.ChatRepositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo700.Model.ChatModels.GroupMessage;

@Repository
public interface GroupMessageRepository extends JpaRepository<GroupMessage, String> {

    // All messages in a group, ordered by time ascending
    @Query("SELECT g FROM GroupMessage g WHERE g.groupId = :groupId ORDER BY g.timestamp ASC")
    List<GroupMessage> findByGroupIdOrderByTimestampAsc(@Param("groupId") String groupId);

    // Messages in a group, paginated (order provided by Pageable)
    @Query("SELECT g FROM GroupMessage g WHERE g.groupId = :groupId")
    List<GroupMessage> findMessagesByGroupIdWithPagination(@Param("groupId") String groupId,
                                                           Pageable pageable);

    // All messages in a group
    @Query("SELECT g FROM GroupMessage g WHERE g.groupId = :groupId")
    List<GroupMessage> findMessagesByGroupId(@Param("groupId") String groupId);

    // Unread messages in a group for a specific user:
    // the user is NOT in read_by, and the message was not sent by that user.
    // Native SQL because read_by is a text[] column, not an @ElementCollection.
    @Query(value = """
            SELECT * FROM group_message
            WHERE group_id = :groupId
              AND :userId <> ALL(read_by)
              AND sender_id <> :userId
            """, nativeQuery = true)
    List<GroupMessage> findUnreadMessagesByGroupId(@Param("groupId") String groupId,
                                                   @Param("userId") String userId);

    // Messages in a group sent by a specific user
    @Query("SELECT g FROM GroupMessage g WHERE g.groupId = :groupId AND g.senderId = :senderId")
    List<GroupMessage> findByGroupIdAndSenderId(@Param("groupId") String groupId,
                                                @Param("senderId") String senderId);

    // Messages across a list of group ids
    @Query("SELECT g FROM GroupMessage g WHERE g.groupId IN :groupIds")
    List<GroupMessage> findMessagesByGroupIdIn(@Param("groupIds") List<String> groupIds);
}
