package com.ortho.platform.formation;

import com.ortho.platform.common.enums.SessionStatus;
import com.ortho.platform.formation.dto.CreateFormationRequest;
import com.ortho.platform.formation.dto.CreateSessionRequest;
import com.ortho.platform.formation.dto.FormationDto;
import com.ortho.platform.formation.dto.SessionDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService formationService;

    public FormationController(FormationService formationService) {
        this.formationService = formationService;
    }

    @GetMapping
    public List<FormationDto> list() {
        return formationService.listPublished();
    }

    @GetMapping("/{id}")
    public FormationDto get(@PathVariable("id") UUID id) {
        return formationService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<FormationDto> create(@Valid @RequestBody CreateFormationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(formationService.create(request));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public FormationDto publish(
            @PathVariable("id") UUID id,
            @RequestParam(name = "published", defaultValue = "true") boolean published) {
        return formationService.setPublished(id, published);
    }

    @GetMapping("/{id}/sessions")
    public List<SessionDto> sessions(@PathVariable("id") UUID id) {
        return formationService.listSessions(id);
    }

    @PostMapping("/{id}/sessions")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<SessionDto> createSession(
            @PathVariable("id") UUID id, @Valid @RequestBody CreateSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(formationService.createSession(id, request));
    }

    @PostMapping("/sessions/{sessionId}/status")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public SessionDto updateSessionStatus(
            @PathVariable("sessionId") UUID sessionId, @RequestParam("status") SessionStatus status) {
        return formationService.updateSessionStatus(sessionId, status);
    }
}
