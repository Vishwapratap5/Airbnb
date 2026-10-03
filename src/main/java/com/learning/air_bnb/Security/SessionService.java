package com.learning.air_bnb.Security;

import com.learning.air_bnb.Entities.Session;
import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Repositories.SessionRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;


@Service
@AllArgsConstructor
public class SessionService {

    private SessionRepository sessionRepository;
    private final int SESSION_COUNT=2;

    public void createSession(UserDetails user, String refreshToken) {
        User currentUser=(User) user;
        List<Session> sessions = sessionRepository
                .findByUser_UserId(currentUser.getUserId());

        if (sessions.size() ==SESSION_COUNT) {
            sessions.sort(Comparator.comparing(Session::getLastUsedAt));
            Session lastUsedAt=sessions.get(0);
            sessionRepository.delete(lastUsedAt);
        }

        Session newSession=new Session();
        newSession.setRefreshToken(refreshToken);
        newSession.setUser(currentUser);
        sessionRepository.save(newSession);
    }

    public void validateSession(String refreshToken) {
        Session session = sessionRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new SessionAuthenticationException("Session not found for refreshToken: "+refreshToken));
        session.setLastUsedAt(LocalDateTime.now());
        sessionRepository.save(session);
    }
}
