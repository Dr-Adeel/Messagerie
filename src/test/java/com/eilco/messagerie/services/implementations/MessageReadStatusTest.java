package com.eilco.messagerie.services.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.eilco.messagerie.repositories.MessageStatusRepository;
import com.eilco.messagerie.repositories.entities.MessageStatus;

@ExtendWith(MockitoExtension.class)
class MessageReadStatusTest {

    @Mock
    private MessageStatusRepository messageStatusRepository;

    private MessageServiceImpl messageService;

    @BeforeEach
    void setUp() {
        messageService = new MessageServiceImpl(null, null, null, messageStatusRepository, null, null, null);
    }

    @Test
    void marksMessageReadForItsRecipient() {
        MessageStatus status = new MessageStatus();
        given(messageStatusRepository.findByMessageIdAndReceiverUsername(7L, "alice"))
                .willReturn(Optional.of(status));

        messageService.markAsRead(7L, "alice");

        assertThat(status.isRead()).isTrue();
        verify(messageStatusRepository).save(status);
    }

    @Test
    void rejectsReadStatusChangesForAnotherUser() {
        given(messageStatusRepository.findByMessageIdAndReceiverUsername(7L, "alice"))
                .willReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> messageService.markAsRead(7L, "alice"));

        verify(messageStatusRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
