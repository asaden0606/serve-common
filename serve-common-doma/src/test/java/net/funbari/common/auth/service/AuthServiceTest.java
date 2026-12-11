package net.funbari.common.auth.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;

import org.junit.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import net.funbari.common.doma.dao.auth.AuthDao;
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDao;
import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.exceptions.BusinessException;

public class AuthServiceTest {

    private static final byte[] SECRET = "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8);

    private static AuthSettings createSettings() {
        return new AuthSettings(() -> "test-salt", "test-pepper", SECRET, "/auth/auto_login");
    }

    private static AuthDao stubAuthDao(AuthUserEntity userById) {
        return (AuthDao) Proxy.newProxyInstance(
                AuthDao.class.getClassLoader(),
                new Class<?>[] { AuthDao.class },
                (proxy, method, args) -> {
                    if ("selectByUserId".equals(method.getName()) || "selectLoginUserById".equals(method.getName())) {
                        return userById;
                    }
                    if ("countEmailFromUser".equals(method.getName())) {
                        return 0;
                    }
                    return null;
                });
    }

    private static AuthLoginHistoryDao stubHistoryDao(AuthLoginHistoryEntity history) {
        return (AuthLoginHistoryDao) Proxy.newProxyInstance(
                AuthLoginHistoryDao.class.getClassLoader(),
                new Class<?>[] { AuthLoginHistoryDao.class },
                (proxy, method, args) -> {
                    if ("selectBySessionId".equals(method.getName())) {
                        return history;
                    }
                    return null;
                });
    }

    @Test
    public void getProfileClearsPasswordHashAndThrowsWhenMissing() {
        var user = new AuthUserEntity();
        user.setUserId(10);
        user.setUserName("alice");
        user.setPasswordHash("secret-hash");

        var service = new AuthService(createSettings(), stubAuthDao(user), stubHistoryDao(null));
        var profile = service.getProfile(10);
        assertEquals("alice", profile.getUserName());
        assertNull(profile.getPasswordHash());

        var missingService = new AuthService(createSettings(), stubAuthDao(null), stubHistoryDao(null));
        assertThrows(BusinessException.class, () -> missingService.getProfile(999));
    }

    @Test
    public void validateLoginHistoryRejectsLoggedOutOrExpiredSession() {
        var service = new AuthService(createSettings(), stubAuthDao(null), stubHistoryDao(null));

        var valid = new AuthLoginHistoryEntity();
        valid.setLoginDate(LocalDateTime.now().minusDays(1));
        service.validateLoginHistory(valid);

        var loggedOut = new AuthLoginHistoryEntity();
        loggedOut.setLoginDate(LocalDateTime.now().minusHours(1));
        loggedOut.setLogoutDate(LocalDateTime.now());
        assertThrows(BusinessException.class, () -> service.validateLoginHistory(loggedOut));

        var expired = new AuthLoginHistoryEntity();
        expired.setLoginDate(LocalDateTime.now().minusMonths(2));
        assertThrows(BusinessException.class, () -> service.validateLoginHistory(expired));
    }

    @Test
    public void validateTokenChecksBearerSignatureAndExpiration() {
        var user = new AuthUserEntity();
        user.setUserId(10);
        user.setUserName("alice");
        var history = new AuthLoginHistoryEntity();
        history.setUserId(10);
        history.setLoginDate(LocalDateTime.now().minusMinutes(5));

        var service = new AuthService(createSettings(), stubAuthDao(user), stubHistoryDao(history));

        assertFalse(service.validateToken(null).isLogin());
        assertFalse(service.validateToken("Basic abc").isLogin());
        assertFalse(service.validateToken("Bearer invalid.jwt.token").isLogin());

        String validJwt = Jwts.builder()
                .subject("10")
                .claim("sessionID", "sess-123")
                .claim("userId", 10)
                .claim("userName", "alice")
                .claim("isAdmin", true)
                .expiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(Keys.hmacShaKeyFor(SECRET), Jwts.SIG.HS256)
                .compact();

        var res = service.validateToken("Bearer " + validJwt);
        assertNotNull(res);
        assertTrue(res.isLogin());
    }
}
