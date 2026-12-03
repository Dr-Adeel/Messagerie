package com.eilco.messagerie.repositories;

import com.eilco.messagerie.repositories.entities.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageStatusRepository extends JpaRepository<MessageStatus, Long> {
    long countByReceiverIdAndIsReadFalse(Long receiverId);
    List<MessageStatus> findByReceiverIdAndIsReadFalse(Long receiverId);

    @Query("SELECT status FROM MessageStatus status WHERE status.message.id = :messageId AND status.receiver.username = :username")
    Optional<MessageStatus> findByMessageIdAndReceiverUsername(@Param("messageId") Long messageId,
                                                               @Param("username") String username);
}
