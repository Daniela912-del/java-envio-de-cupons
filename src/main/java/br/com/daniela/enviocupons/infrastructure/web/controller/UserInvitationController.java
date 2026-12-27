package br.com.daniela.enviocupons.infrastructure.web.controller;

import br.com.daniela.enviocupons.infrastructure.web.dto.ActivateAccountRequest;
import br.com.daniela.enviocupons.infrastructure.web.dto.UserInvitationRequest;
import br.com.daniela.enviocupons.service.UserInvitationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserInvitationController {
    private final UserInvitationService invitationService;

    public UserInvitationController(UserInvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/api/auth/invitations")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserInvitationService.InvitationCreated> invite(
            @Valid @RequestBody UserInvitationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationService.invite(request));
    }

    @PostMapping("/api/auth/activate")
    public UserInvitationService.ActivatedAccount activate(@Valid @RequestBody ActivateAccountRequest request) {
        return invitationService.activate(request);
    }
}