package com.eilco.messagerie.models.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MessageRequest {

    @NotBlank(message = "Le contenu du message ne peut pas être vide.")
    private String content;

    // Optional: sender is taken from the authenticated principal, not the request body.
    private Long senderId;

    private Long receiverUserId;

    private Long receiverGroupId;
}
