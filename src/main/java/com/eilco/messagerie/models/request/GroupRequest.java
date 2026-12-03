package com.eilco.messagerie.models.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GroupRequest {

    @NotBlank(message = "Le nom du groupe est requis.")
    @Size(min = 3, max = 100, message = "Le nom doit contenir entre 3 et 100 caractères.")
    private String name;

    // Optional: creator is taken from the authenticated principal, not the request body.
    private Long creatorId;

}