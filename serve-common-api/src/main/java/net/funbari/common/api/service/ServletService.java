package net.funbari.common.api.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import net.funbari.common.auth.service.AuthService;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.exceptions.BusinessException;

public class ServletService {
    private static final Logger log = LogManager.getLogger(ServletService.class);
    private final AuthService authService;
    private final byte[] tokenSecretBytes;
    private final String clientUrl;
    private static final DateTimeFormatter CURRENT_DATE_DTF = DateTimeFormatter.ofPattern("yyyyMMdd");
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".pdf", ".txt", ".csv"
    );

    public ServletService(AuthService authService, byte[] tokenSecretBytes, String clientUrl) {
        this.authService = authService;
        this.tokenSecretBytes = Objects.requireNonNull(tokenSecretBytes, "tokenSecretBytes must not be null");
        this.clientUrl = clientUrl;
    }

    public String getClientUrl() {
        return clientUrl;
    }

    public String getHostname(HttpServletRequest request) {
        if (this.clientUrl != null && !this.clientUrl.isBlank()) {
            return this.clientUrl;
        }
        if (request != null && request.getServerName() != null && !request.getServerName().isBlank()) {
            var serverName = request.getServerName();
            if ("localhost".equals(serverName)) {
                return "http://localhost:3001";
            }
            var scheme = request.getScheme() != null ? request.getScheme() : "http";
            var port = request.getServerPort();
            if (port == 80 || port == 443 || port <= 0) {
                return scheme + "://" + serverName;
            }
            return scheme + "://" + serverName + ":" + port;
        }
        return "http://localhost:3001";
    }

    public static String resolveLocalIpAddress() {
        try {
            var interfaces = java.net.NetworkInterface.getNetworkInterfaces();
            String fallbackIp = null;
            while (interfaces != null && interfaces.hasMoreElements()) {
                var iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp() || iface.isVirtual()) continue;
                var name = iface.getName().toLowerCase();
                var displayName = iface.getDisplayName().toLowerCase();
                if (name.contains("vmnet") || name.contains("vbox") || name.contains("docker") || name.contains("wsl")
                        || displayName.contains("vmware") || displayName.contains("virtual") || displayName.contains("hyper-v")) {
                    continue;
                }
                var addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    var addr = addresses.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        var ip = addr.getHostAddress();
                        if (ip.startsWith("192.168.")) {
                            return ip;
                        }
                        if (fallbackIp == null) {
                            fallbackIp = ip;
                        }
                    }
                }
            }
            if (fallbackIp != null) {
                return fallbackIp;
            }
            var localHost = java.net.InetAddress.getLocalHost();
            if (localHost != null && !localHost.isLoopbackAddress()) {
                return localHost.getHostAddress();
            }
        } catch (Exception ex) {
            log.warn("Failed to resolve local IP address, falling back to 127.0.0.1", ex);
        }
        return "127.0.0.1";
    }

    public String getIpHostname(HttpServletRequest request) {
        String ip = resolveLocalIpAddress();
        int port = 3001;
        String scheme = "http";
        if (this.clientUrl != null && !this.clientUrl.isBlank()) {
            try {
                var uri = java.net.URI.create(this.clientUrl);
                if (uri.getPort() > 0) {
                    port = uri.getPort();
                } else if ("https".equalsIgnoreCase(uri.getScheme())) {
                    port = 443;
                    scheme = "https";
                } else if ("http".equalsIgnoreCase(uri.getScheme())) {
                    port = 80;
                }
            } catch (Exception ignored) {
            }
        } else if (request != null) {
            if (request.getScheme() != null) {
                scheme = request.getScheme();
            }
            if (request.getServerPort() > 0) {
                port = request.getServerPort();
            }
        }
        if (port == 80 || port == 443) {
            return scheme + "://" + ip;
        }
        return scheme + "://" + ip + ":" + port;
    }

    public String createOutPath(FormDataContentDisposition fileDetail) {
        var name = new File(fileDetail.getFileName()).getName();
        int dotIdx = name.lastIndexOf(".");
        if (dotIdx < 0) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "拡張子がありません");
        }
        var ext = name.substring(dotIdx).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "許可されていないファイル形式です: " + ext);
        }
        var upDir = LocalDate.now().format(CURRENT_DATE_DTF) + "/";
        var headText = UUID.randomUUID().toString();
        return upDir + headText + ext;
    }

    public String writeStreamFile(String realPath, InputStream inputStream, FormDataContentDisposition fileDetail) {
        if (inputStream == null || fileDetail == null || fileDetail.getFileName() == null || fileDetail.getFileName().isEmpty()) {
            return null;
        }
        try {
            String fileName = createOutPath(fileDetail);
            var targetPath = targetPath(realPath, fileName);
            try (var out = Files.newOutputStream(targetPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                byte[] buf = new byte[8192];
                long total = 0;
                int n;
                while ((n = inputStream.read(buf)) != -1) {
                    total += n;
                    if (total > MAX_FILE_SIZE) {
                        out.close();
                        Files.deleteIfExists(targetPath);
                        throw new BusinessException(CommonErrors.INVALID_DATA, "ファイルサイズが上限（10MB）を超えています");
                    }
                    out.write(buf, 0, n);
                }
            }
            return fileName;
        } catch (IOException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        }
    }

    public boolean deleteFile(String realPath, String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        try {
            var target = targetPath(realPath, fileName);
            return Files.deleteIfExists(target);
        } catch (Exception ex) {
            return false;
        }
    }

    private Path targetPath(String realPath, String fileName) {
        try {
            String uploadDir = realPath + File.separator + "uploads";
            Path uploadDirPath = Paths.get(uploadDir).toAbsolutePath().normalize();

            if (!Files.exists(uploadDirPath)) {
                Files.createDirectories(uploadDirPath);
            }

            Path targetPath = uploadDirPath.resolve(fileName).normalize();
            if (!targetPath.startsWith(uploadDirPath)) {
                throw new BusinessException(CommonErrors.INVALID_DATA, "不正な保存先パスです");
            }
            if (targetPath.getParent() != null && !Files.exists(targetPath.getParent())) {
                Files.createDirectories(targetPath.getParent());
            }
            return targetPath;
        } catch (IOException ex) {
            throw new BusinessException(CommonErrors.FILE_OPEN, ex);
        }
    }

    public void logout(HttpServletRequest request) {
        var token = this.getSessionId(request);
        this.authService.logout(token);
    }

    private String getSessionId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        String token = null;
        if (authHeader != null && authHeader.toLowerCase().startsWith("bearer ")) {
            token = authHeader.substring(7).trim();
        } else {
            token = request.getHeader("X-Auth-Token");
        }

        if (token == null || token.isEmpty()) {
            return null;
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(tokenSecretBytes))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims.get("sessionID", String.class);
        } catch (Exception e) {
            return null;
        }
    }

    public AuthUserEntity getUser(HttpServletRequest request) {
        var sessionId = this.getSessionId(request);
        return this.authService.findUserBySessionId(sessionId);
    }

    public AuthUserEntity requireOwnerOrAdmin(HttpServletRequest request, Integer ownerUserId, String message) {
        var user = this.getUser(request);
        if (user == null || (!Boolean.TRUE.equals(user.getIsAdmin())
                && (ownerUserId == null || !Objects.equals(user.getUserId(), ownerUserId)))) {
            throw new BusinessException(CommonErrors.CHECK, message);
        }
        return user;
    }
}
