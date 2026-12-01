package net.funbari.common.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.seasar.doma.jdbc.Config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import net.funbari.common.auth.model.AdminUserListItem;
import net.funbari.common.auth.model.HasSessionResponse;
import net.funbari.common.auth.model.LoginResponse;
import net.funbari.common.auth.model.LoginUrlResponse;
import net.funbari.common.auth.model.SignupCreate2Json;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.doma.dao.auth.AuthDao;
import net.funbari.common.doma.dao.auth.AuthDaoImpl;
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDao;
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDaoImpl;
import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity;
import net.funbari.common.doma.entity.auth.AuthResetPasswordEntity;
import net.funbari.common.doma.entity.auth.AuthSignupEntity;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.exceptions.BusinessException;

public class AuthService {
    public static final int TOKEN_EXPIRE_MONTHS = 1;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final char[] ALPHANUMERIC_CHARS =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

    private static String generateSecureAlphanumeric(int count) {
        char[] buffer = new char[count];
        for (int i = 0; i < count; i++) {
            buffer[i] = ALPHANUMERIC_CHARS[SECURE_RANDOM.nextInt(ALPHANUMERIC_CHARS.length)];
        }
        return new String(buffer);
    }

    private final AuthSettings settings;
    private final AuthDao authDao;
    private final AuthLoginHistoryDao historyDao;

    public AuthService(Config domaConfig, AuthSettings settings) {
        this(
                settings,
                new AuthDaoImpl(Objects.requireNonNull(domaConfig, "domaConfig must not be null")),
                new AuthLoginHistoryDaoImpl(domaConfig));
    }

    public AuthService(AuthSettings settings, AuthDao authDao, AuthLoginHistoryDao historyDao) {
        this.settings = Objects.requireNonNull(settings, "settings must not be null");
        this.authDao = Objects.requireNonNull(authDao, "authDao must not be null");
        this.historyDao = Objects.requireNonNull(historyDao, "historyDao must not be null");
    }

    public List<AdminUserListItem> getAdminUsers() {
        return this.authDao.selectAllUsers().stream()
                .map(user -> {
                    var item = new AdminUserListItem();
                    item.setUserId(user.getUserId());
                    item.setUserName(user.getUserName());
                    item.setRole(Boolean.TRUE.equals(user.getIsAdmin()) ? "管理者" : "一般");
                    item.setEmail(user.getEmail());
                    return item;
                })
                .toList();
    }

    public AuthUserEntity getProfile(int userId) {
        var profile = this.authDao.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(CommonErrors.SQL_SELECT, "ユーザー");
        }
        profile.setPasswordHash(null);
        return profile;
    }

    public void validateLoginHistory(AuthLoginHistoryEntity history) {
        if (history.getLogoutDate() != null) {
            throw new BusinessException(CommonErrors.ALREADY_LOGOUT);
        }
        if (history.getLoginDate() != null
                && history.getLoginDate().plusMonths(TOKEN_EXPIRE_MONTHS).isBefore(LocalDateTime.now())) {
            throw new BusinessException(CommonErrors.EXPIRE_DATE, "セッションの有効期限が切れています");
        }
    }

    public void validateUser(AuthUserEntity users) {
        if (!this.checkExpireDate(users)) {
            throw new BusinessException(CommonErrors.EXPIRE_DATE);
        }
        if (users.getRemaingTime() != null && !this.checkRemaingTime(users)) {
            throw new BusinessException(CommonErrors.OVER_LOGIN_COUNT);
        }
    }

    public AuthUserEntity findUserBySessionId(String sessionId) {
        var history = this.historyDao.selectBySessionId(sessionId);
        if (history == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "履歴");
        }
        validateLoginHistory(history);
        var user = this.findUserUserId(history.getUserId());
        if (user == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー");
        }
        validateUser(user);
        return user;
    }

    public HasSessionResponse validateToken(String authHeader) {
        var response = new HasSessionResponse();
        response.setLogin(false);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return response;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(settings.getTokenSecretBytes()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String sessionId = claims.get("sessionID", String.class);
            this.findUserBySessionId(sessionId);
            response.setLogin(true);
        } catch (Exception e) {
            response.setLogin(false);
        }

        return response;
    }

    public boolean validateAdminToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.substring(7);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(settings.getTokenSecretBytes()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String sessionId = claims.get("sessionID", String.class);
            var user = this.findUserBySessionId(sessionId);
            return user != null && Boolean.TRUE.equals(user.getIsAdmin());
        } catch (Exception e) {
            return false;
        }
    }

    public AuthUserEntity findUserUserId(int userId) {
        return this.authDao.selectLoginUserById(userId);
    }

    public AuthSignupEntity getSignupInfo(String key) {
        var signup = this.authDao.selectSignupById(key);
        if (signup == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "Signup");
        }
        if (!Boolean.TRUE.equals(signup.getEnabled())) {
            throw new BusinessException(CommonErrors.INVALIDATE_KEY);
        }
        if (signup.getCreatedAt() == null || signup.getCreatedAt().plusDays(1).isBefore(LocalDateTime.now())) {
            throw new BusinessException(CommonErrors.EXPIRE_DATE);
        }
        return signup;
    }

    public void logout(String sessionId) {
        var history = new AuthLoginHistoryEntity();
        history.setSessionId(sessionId);
        history.setLogoutDate(LocalDateTime.now());
        this.historyDao.updateLogoutDate(history);
    }

    public SignupCreate2Json signup2(String key, String password, String userName) {
        var signup = this.getSignupInfo(key);
        var email = signup.getEmail();
        var hash = this.createPasswordHash(password, settings.getSalt());
        var users = new AuthUserEntity();
        users.setUserId(this.authDao.nextUserId());
        users.setUserName(userName);
        users.setPasswordHash(hash);
        users.setEmail(email);
        users.setIsNormal(true);
        users.setIsAdmin(false);

        if (0 < this.authDao.countEmailFromUser(email)) {
            throw new BusinessException(CommonErrors.ALREADY_USE, "メールアドレス");
        }
        if (this.authDao.insert(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "ユーザー");
        }

        signup.setSignupKey(key);
        signup.setEnabled(false);
        if (this.authDao.updateDisableSignup(signup) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "Signup");
        }

        var result = new SignupCreate2Json();
        result.setHash(hash);
        result.setUsers(users);
        return result;
    }

    public String createPasswordHash(String password, String salt) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            var bytes = digest.digest((salt + password + settings.getPepper()).getBytes());
            var sb = new StringBuilder();
            for (var d : bytes) {
                sb.append(String.format("%02X", d));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new BusinessException(CommonErrors.CREATE_PASSWORD, ex);
        }
    }

    public void resetPassword(String key, String password) {
        var resetPassword = this.resetPasswordGet(key);
        var email = resetPassword.getEmail();
        var users = this.authDao.selectLoginUserByEmail(email);
        if (users == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー");
        }
        var hash = this.createPasswordHash(password, settings.getSalt());
        users.setPasswordHash(hash);
        if (this.authDao.updatePassword(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "ユーザー");
        }

        resetPassword.setResetKey(key);
        resetPassword.setEnabled(false);
        if (this.authDao.updateDisableReset(resetPassword) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "リセット情報");
        }
    }

    public String createResetPasswordKey(String emailAddress) {
        if (this.authDao.countEmailFromUser(emailAddress) == 0) {
            throw new BusinessException(CommonErrors.SQL_SELECT, "E-メール");
        }

        var resetPasswordKey = generateSecureAlphanumeric(20);
        var resetPassword = new AuthResetPasswordEntity();
        resetPassword.setEmail(emailAddress);
        resetPassword.setResetKey(resetPasswordKey);
        resetPassword.setCreatedAt(LocalDateTime.now());
        resetPassword.setEnabled(true);
        if (this.authDao.insertResetPassword(resetPassword) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "Signup");
        }

        return resetPasswordKey;
    }

    public String createSignupKey(String emailAddress) {
        var signupKey = generateSecureAlphanumeric(20);
        if (0 < this.authDao.countEmailFromUser(emailAddress)) {
            throw new BusinessException(CommonErrors.ALREADY_USE, "メールアドレス");
        }

        var signup = new AuthSignupEntity();
        signup.setEmail(emailAddress);
        signup.setSignupKey(signupKey);
        signup.setCreatedAt(LocalDateTime.now());
        signup.setEnabled(true);
        if (this.authDao.insertSignup(signup) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "Signup");
        }
        return signupKey;
    }

    public AuthResetPasswordEntity resetPasswordGet(String key) {
        var resetPassword = this.authDao.selectResetPasswordById(key);
        if (resetPassword == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "パスワード");
        }
        if (!Boolean.TRUE.equals(resetPassword.getEnabled())) {
            throw new BusinessException(CommonErrors.INVALIDATE_KEY);
        }
        if (resetPassword.getCreatedAt() == null
                || resetPassword.getCreatedAt().plusDays(1).isBefore(LocalDateTime.now())) {
            throw new BusinessException(CommonErrors.EXPIRE_DATE);
        }
        return resetPassword;
    }

    public AuthResetPasswordEntity selectResetPassword(String key) {
        return this.authDao.selectResetPasswordById(key);
    }

    public int updateDisableReset(AuthResetPasswordEntity resetPassword) {
        return this.authDao.updateDisableReset(resetPassword);
    }

    public int updatePassword(AuthUserEntity users) {
        return this.authDao.updatePassword(users);
    }

    public AuthUserEntity selectLoginUserByEmail(String email) {
        return this.authDao.selectLoginUserByEmail(email);
    }

    public int updateDisableSignup(AuthSignupEntity signup) {
        return this.authDao.updateDisableSignup(signup);
    }

    public int countEmail(String email) {
        return this.authDao.countEmailFromUser(email);
    }

    public int insert(AuthUserEntity user) {
        return this.authDao.insert(user);
    }

    public int insertResetPassword(AuthResetPasswordEntity resetPassword) {
        return this.authDao.insertResetPassword(resetPassword);
    }

    public int insertSignup(AuthSignupEntity signup) {
        return this.authDao.insertSignup(signup);
    }

    public int nextId() {
        return this.authDao.nextUserId();
    }

    public String createPasswordHash(String password) {
        return this.createPasswordHash(password, settings.getSalt());
    }

    public void canLogin(AuthUserEntity users, String passwordHash) {
        if (users == null || passwordHash == null) {
            throw new BusinessException(CommonErrors.LOGIN);
        }
        if (!this.checkPassword(users, passwordHash)) {
            throw new BusinessException(CommonErrors.LOGIN);
        }
        this.validateUser(users);
    }

    public LoginResponse login(AuthUserEntity users, String hash) {
        canLogin(users, hash);

        if (users.getRemaingTime() != null) {
            users.setRemaingTime(users.getRemaingTime() - 1);
            authDao.updateRemaingTime(users);
        }

        String sessionId = UUID.randomUUID().toString();
        LocalDateTime expireDate = LocalDateTime.now().plusMonths(TOKEN_EXPIRE_MONTHS);
        Date expiration = Date.from(expireDate.atZone(ZoneId.of("Asia/Tokyo")).toInstant());

        String token = Jwts.builder()
                .claim("sessionID", sessionId)
                .claim("userId", users.getUserId())
                .claim("userName", users.getUserName())
                .claim("isAdmin", users.getIsAdmin())
                .expiration(expiration)
                .signWith(Keys.hmacShaKeyFor(settings.getTokenSecretBytes()), Jwts.SIG.HS256)
                .compact();

        var history = new AuthLoginHistoryEntity();
        history.setSessionId(sessionId);
        history.setUserId(users.getUserId());
        history.setLoginDate(LocalDateTime.now());
        this.historyDao.insert(history);

        users.setPasswordHash(null);
        var result = new LoginResponse();
        result.setUsers(users);
        result.setToken(token);
        result.setExpireDate(expireDate);

        return result;
    }

    public AuthUserEntity selectLoginUserById(int userId) {
        return authDao.selectLoginUserById(userId);
    }

    public AuthSignupEntity selectSignupEmail(String email) {
        return this.authDao.selectSignupById(email);
    }

    public boolean checkPassword(AuthUserEntity user, String hash) {
        if (user == null || hash == null || user.getPasswordHash() == null) {
            return false;
        }
        return MessageDigest.isEqual(
                hash.getBytes(StandardCharsets.UTF_8),
                user.getPasswordHash().getBytes(StandardCharsets.UTF_8));
    }

    public boolean checkExpireDate(AuthUserEntity user) {
        var dateTime = user.getExpireTime();
        if (dateTime == null) {
            return true;
        }
        return LocalDateTime.now().compareTo(dateTime) < 0;
    }

    public boolean checkRemaingTime(AuthUserEntity user) {
        var remaingTime = user.getRemaingTime();
        if (remaingTime == null) {
            return true;
        }
        return 0 <= remaingTime;
    }

    public void deleteUser(int userId) {
        var users = new AuthUserEntity();
        users.setUserId(userId);
        if (authDao.deleteUser(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_DELETE, "ユーザー");
        }
    }

    public void editPassword(String password, int userId) {
        var users = new AuthUserEntity();
        users.setUserId(userId);
        users.setPasswordHash(this.createPasswordHash(password, settings.getSalt()));

        if (authDao.updatePassword(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報");
        }
    }

    public void editUser(int userId, String userName, String email) {
        var users = new AuthUserEntity();
        users.setUserId(userId);
        users.setUserName(userName);
        users.setEmail(email);

        if (authDao.updateBasic(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報");
        }
    }

    public void updateIsAdmin(boolean isAdmin, AuthUserEntity user) {
        user.setIsAdmin(isAdmin);
        if (authDao.updateIsAdmin(user) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報");
        }
    }

    public void updateIsAdmin(boolean isAdmin, int userId) {
        var user = new AuthUserEntity();
        user.setUserId(userId);
        user.setIsAdmin(isAdmin);
        if (authDao.updateIsAdmin(user) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報");
        }
    }

    public void addGuest(int expireDays, Integer remaingTime) {
        var password = generateSecureAlphanumeric(20);
        var hash = this.createPasswordHash(password, settings.getSalt());
        var users = new AuthUserEntity();
        users.setUserId(authDao.nextUserId());
        users.setUserName("Guest");
        users.setPasswordHash(hash);
        users.setEmail(null);
        users.setIsAdmin(false);
        users.setIsNormal(false);
        users.setExpireTime(LocalDateTime.now().plusDays(expireDays));
        users.setRemaingTime(remaingTime);

        if (authDao.insert(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "ユーザー情報");
        }
    }

    public void addUser(String password, String userName, String email, boolean isAdmin) {
        var hash = this.createPasswordHash(password, settings.getSalt());
        var users = new AuthUserEntity();
        users.setUserId(authDao.nextUserId());
        users.setUserName(userName);
        users.setPasswordHash(hash);
        users.setEmail(email);
        users.setIsNormal(true);
        users.setIsAdmin(isAdmin);

        if (authDao.insert(users) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "ユーザー情報");
        }
    }

    public LoginUrlResponse getLoginUrl(int userId, String hostname) {
        return getLoginUrl(userId, hostname, hostname, null);
    }

    public LoginUrlResponse getLoginUrl(int userId, String hostname, String ipHostname, String localIp) {
        var user = authDao.selectLoginUserById(userId);
        if (user == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー");
        }
        var hash = user.getPasswordHash();
        var path = settings.getAutoLoginPath();
        var url = (ipHostname != null ? ipHostname : hostname) + path + "?u=" + userId + "&h=" + hash;

        var result = new LoginUrlResponse();
        result.setUrl(url);
        result.setIpUrl(url);
        result.setLocalUrl(hostname + path + "?u=" + userId + "&h=" + hash);
        result.setIp(localIp);

        return result;
    }
}
