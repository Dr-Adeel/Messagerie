package com.eilco.messagerie.listeners;

import com.eilco.messagerie.repositories.UserRepository;
import com.eilco.messagerie.repositories.entities.User;
import com.eilco.messagerie.repositories.entities.UserStatus;
import com.eilco.messagerie.services.interfaces.IUserSessionService;
import com.eilco.messagerie.websocket.dto.UserStatusNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final UserRepository userRepository;
    private final IUserSessionService userSessionService;
    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = headerAccessor.getUser() != null ? headerAccessor.getUser().getName() : null;
        String sessionId = headerAccessor.getSessionId();

        if (username != null && sessionId != null) {
            boolean wasOnline = userSessionService.isUserOnline(username);
            userSessionService.addSession(sessionId, username);
            if (!wasOnline) {
                log.info("User connected: {}", username);
                updateUserStatus(username, UserStatus.ONLINE);
                messagingTemplate.convertAndSend("/topic/user.status",
                        new UserStatusNotification(username, true));
            }
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = userSessionService.removeSession(headerAccessor.getSessionId());

        if (username != null && !userSessionService.isUserOnline(username)) {
            log.info("User disconnected: {}", username);
            updateUserStatus(username, UserStatus.OFFLINE);
            messagingTemplate.convertAndSend("/topic/user.status",
                    new UserStatusNotification(username, false));
        }
    }

    private void updateUserStatus(String username, UserStatus status) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setStatus(status);
            userRepository.save(user);
        }
    }
}
