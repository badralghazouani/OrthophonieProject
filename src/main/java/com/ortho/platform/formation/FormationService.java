package com.ortho.platform.formation;

import com.ortho.platform.common.enums.SessionStatus;
import com.ortho.platform.common.exception.NotFoundException;
import com.ortho.platform.formation.dto.CreateFormationRequest;
import com.ortho.platform.formation.dto.CreateSessionRequest;
import com.ortho.platform.formation.dto.FormationDto;
import com.ortho.platform.formation.dto.SessionDto;
import com.ortho.platform.security.CurrentUserProvider;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FormationService {

    private final FormationRepository formationRepository;
    private final FormationSessionRepository sessionRepository;
    private final CurrentUserProvider currentUserProvider;

    public FormationService(
            FormationRepository formationRepository,
            FormationSessionRepository sessionRepository,
            CurrentUserProvider currentUserProvider) {
        this.formationRepository = formationRepository;
        this.sessionRepository = sessionRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<FormationDto> listPublished() {
        return formationRepository.findAllByPublishedTrue().stream()
                .map(FormationMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public FormationDto get(UUID publicId) {
        return FormationMapper.toDto(findFormation(publicId));
    }

    @Transactional
    public FormationDto create(CreateFormationRequest request) {
        Formation formation = new Formation();
        formation.setTitle(request.title());
        formation.setDescription(request.description());
        formation.setAccessType(request.accessType());
        formation.setBasePrice(request.basePrice());
        formation.setCurrency(request.currency());
        formation.setInstructor(currentUserProvider.currentUser());
        return FormationMapper.toDto(formationRepository.save(formation));
    }

    @Transactional
    public FormationDto setPublished(UUID publicId, boolean published) {
        Formation formation = findFormation(publicId);
        formation.setPublished(published);
        return FormationMapper.toDto(formation);
    }

    @Transactional(readOnly = true)
    public List<SessionDto> listSessions(UUID formationPublicId) {
        Formation formation = findFormation(formationPublicId);
        return sessionRepository.findAllByFormationId(formation.getId()).stream()
                .map(FormationMapper::toDto)
                .toList();
    }

    @Transactional
    public SessionDto createSession(UUID formationPublicId, CreateSessionRequest request) {
        Formation formation = findFormation(formationPublicId);
        FormationSession session = new FormationSession();
        session.setFormation(formation);
        session.setName(request.name());
        session.setStartDate(request.startDate());
        session.setEndDate(request.endDate());
        session.setCapacity(request.capacity());
        session.setStatus(SessionStatus.DRAFT);
        return FormationMapper.toDto(sessionRepository.save(session));
    }

    @Transactional
    public SessionDto updateSessionStatus(UUID sessionPublicId, SessionStatus status) {
        FormationSession session = findSession(sessionPublicId);
        session.setStatus(status);
        return FormationMapper.toDto(session);
    }

    public Formation findFormation(UUID publicId) {
        return formationRepository
                .findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Formation not found: " + publicId));
    }

    public FormationSession findSession(UUID publicId) {
        return sessionRepository
                .findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Session not found: " + publicId));
    }
}
