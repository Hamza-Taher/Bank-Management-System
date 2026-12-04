package error.banksystem.server.auth;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory server-side session store with sliding expiration.
 */
public class SessionManager {

    public static final String COOKIE_NAME = "BANK_SESSION";
    public static final Duration SESSION_TTL = Duration.ofMinutes(15);

    private static final int TOKEN_BYTES = 32;

    public record Session(long userId, String username, String role, Instant expiresAt) {
        public boolean isExpired(Instant now) {
            return expiresAt == null || !expiresAt.isAfter(now);
        }

        public Session refresh(Instant now) {
            return new Session(userId, username, role, now.plus(SESSION_TTL));
        }
    }

    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

    public String create(long userId, String username, String role) {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String token = encoder.encodeToString(bytes);
        sessions.put(token, new Session(userId, username, role, Instant.now().plus(SESSION_TTL)));
        return token;
    }

    public Session get(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Instant now = Instant.now();
        Session current = sessions.get(token);
        if (current == null) {
            return null;
        }
        if (current.isExpired(now)) {
            sessions.remove(token, current);
            return null;
        }
        Session refreshed = current.refresh(now);
        sessions.replace(token, current, refreshed);
        return refreshed;
    }

    public void invalidate(String token) {
        if (token != null && !token.isBlank()) {
            sessions.remove(token);
        }
    }
}
