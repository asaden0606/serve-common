package net.funbari.common.api.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;

import jakarta.servlet.http.HttpServletRequest;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.junit.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import net.funbari.common.auth.service.AuthService;
import net.funbari.common.auth.service.AuthSettings;
import net.funbari.common.doma.dao.auth.AuthDao;
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDao;
import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.exceptions.BusinessException;

public class ServletServiceTest {

    private static final byte[] SECRET = "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8);

    private static ServletService createServletService(AuthUserEntity sessionUser) {
        var settings = new AuthSettings(() -> "salt", "pepper", SECRET, "/auth/auto_login");
        var authDao = (AuthDao) Proxy.newProxyInstance(
                AuthDao.class.getClassLoader(),
                new Class<?>[] { AuthDao.class },
                (p, m, a) -> "selectLoginUserById".equals(m.getName()) ? sessionUser : null);
        var history = new AuthLoginHistoryEntity();
        history.setUserId(sessionUser != null ? sessionUser.getUserId() : 0);
        var historyDao = (AuthLoginHistoryDao) Proxy.newProxyInstance(
                AuthLoginHistoryDao.class.getClassLoader(),
                new Class<?>[] { AuthLoginHistoryDao.class },
                (p, m, a) -> "selectBySessionId".equals(m.getName()) ? (sessionUser != null ? history : null) : null);
        return new ServletService(new AuthService(settings, authDao, historyDao), SECRET, "http://localhost:3001");
    }

    private static HttpServletRequest stubRequestWithSession(String sessionId) {
        String jwt = sessionId == null ? null : Jwts.builder()
                .claim("sessionID", sessionId)
                .expiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(Keys.hmacShaKeyFor(SECRET), Jwts.SIG.HS256)
                .compact();
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] { HttpServletRequest.class },
                (proxy, method, args) -> {
                    if ("getHeader".equals(method.getName()) && args != null && args.length == 1) {
                        String headerName = (String) args[0];
                        if ("Authorization".equalsIgnoreCase(headerName) && jwt != null) {
                            return "Bearer " + jwt;
                        }
                    }
                    return null;
                });
    }

    @Test
    public void createOutPathRejectsUnsafeOrMissingExtensions() {
        var service = createServletService(null);

        var okDetail = FormDataContentDisposition.name("file").fileName("../../test.PNG").build();
        String path = service.createOutPath(okDetail);
        assertTrue(path.endsWith(".png"));
        assertFalse(path.contains(".."));

        var noExt = FormDataContentDisposition.name("file").fileName("README").build();
        assertThrows(BusinessException.class, () -> service.createOutPath(noExt));

        var badExt = FormDataContentDisposition.name("file").fileName("malware.exe").build();
        assertThrows(BusinessException.class, () -> service.createOutPath(badExt));
    }

    @Test
    public void writeStreamFileSavesValidFileAndRejectsOverMaxSize() throws Exception {
        var service = createServletService(null);
        Path tempDir = Files.createTempDirectory("serve-common-upload-test");
        try {
            var detail = FormDataContentDisposition.name("file").fileName("sample.txt").build();
            String savedRelPath = service.writeStreamFile(
                    tempDir.toString(),
                    new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)),
                    detail);
            assertNotNull(savedRelPath);
            assertTrue(Files.exists(tempDir.resolve("uploads").resolve(savedRelPath)));
            assertTrue(service.deleteFile(tempDir.toString(), savedRelPath));

            byte[] oversized = new byte[(int) ServletService.MAX_FILE_SIZE + 1];
            assertThrows(BusinessException.class, () -> service.writeStreamFile(
                    tempDir.toString(),
                    new ByteArrayInputStream(oversized),
                    detail));
        } finally {
            Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> p.toFile().delete());
        }
    }

    @Test
    public void requireOwnerOrAdminEnforcesOwnershipAndAdminPrivilege() {
        var owner = new AuthUserEntity();
        owner.setUserId(100);
        owner.setIsAdmin(false);
        var ownerService = createServletService(owner);
        var req = stubRequestWithSession("sess-1");

        assertEquals(Integer.valueOf(100), ownerService.requireOwnerOrAdmin(req, 100, "NG").getUserId());
        assertThrows(BusinessException.class, () -> ownerService.requireOwnerOrAdmin(req, 200, "NG"));

        var admin = new AuthUserEntity();
        admin.setUserId(1);
        admin.setIsAdmin(true);
        var adminService = createServletService(admin);
        assertEquals(Integer.valueOf(1), adminService.requireOwnerOrAdmin(req, 200, "NG").getUserId());
    }
}
