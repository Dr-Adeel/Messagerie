package com.eilco.messagerie.services.implementations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserSessionServiceTest {

    @Test
    void userRemainsOnlineUntilTheLastSessionCloses() {
        UserSessionService service = new UserSessionService();
        service.addSession("session-1", "alice");
        service.addSession("session-2", "alice");

        assertEquals(2, service.getUserSessionCount("alice"));
        assertEquals("alice", service.removeSession("session-1"));
        assertTrue(service.isUserOnline("alice"));

        assertEquals("alice", service.removeSession("session-2"));
        assertFalse(service.isUserOnline("alice"));
    }

    @Test
    void removingUnknownSessionDoesNotChangeOnlineUsers() {
        UserSessionService service = new UserSessionService();
        service.addSession("session-1", "alice");

        assertEquals(null, service.removeSession("unknown"));
        assertTrue(service.isUserOnline("alice"));
    }
}
