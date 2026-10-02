package com.uc.ms_security.mapper;

import com.uc.ms_security.dto.session.CreateSessionDTO;
import com.uc.ms_security.dto.session.SessionResponseDTO;
import com.uc.ms_security.dto.session.UpdateSessionDTO;
import com.uc.ms_security.entity.Session;
import com.uc.ms_security.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SessionMapper {

    public Session toEntity(CreateSessionDTO dto, User user) {
        Session session = new Session();
        session.setToken(dto.getToken());
        session.setExpirationDate(dto.getExpirationDate());
        session.setCode2FA(dto.getCode2FA());
        session.setUser(user);
        return session;
    }

    public void updateEntity(UpdateSessionDTO dto, Session session, User user) {
        session.setToken(dto.getToken());
        session.setExpirationDate(dto.getExpirationDate());
        session.setCode2FA(dto.getCode2FA());
        session.setUser(user);
    }

    public SessionResponseDTO toResponseDTO(Session session) {
        return new SessionResponseDTO(
                session.getId(),
                session.getExpirationDate(),
                session.getUser().getId()
        );
    }

    public List<SessionResponseDTO> toResponseDTOList(List<Session> sessions) {
        return sessions.stream().map(this::toResponseDTO).toList();
    }
}
