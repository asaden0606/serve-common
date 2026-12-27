package net.funbari.common.auth.service

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date
import java.util.UUID
import net.funbari.common.auth.model.AdminUserListItem
import net.funbari.common.auth.model.HasSessionResponse
import net.funbari.common.auth.model.LoginResponse
import net.funbari.common.auth.model.LoginUrlResponse
import net.funbari.common.auth.model.SignupCreate2Json
import net.funbari.common.constant.CommonErrors
import net.funbari.common.doma.dao.auth.AuthDao
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDao
import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity
import net.funbari.common.doma.entity.auth.AuthResetPasswordEntity
import net.funbari.common.doma.entity.auth.AuthSignupEntity
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.exceptions.BusinessException
import org.seasar.doma.jdbc.Config

open class AuthService(
    private val settings: AuthSettings,
    private val authDao: AuthDao,
    private val historyDao: AuthLoginHistoryDao,
) {
    constructor(domaConfig: Config, settings: AuthSettings) : this(
        settings,
        createDao(domaConfig, "net.funbari.common.doma.dao.auth.AuthDaoImpl", AuthDao::class.java),
        createDao(
            domaConfig,
            "net.funbari.common.doma.dao.auth.AuthLoginHistoryDaoImpl",
            AuthLoginHistoryDao::class.java,
        ),
    )

    open fun getAdminUsers(): List<AdminUserListItem> =
        this.authDao.selectAllUsers().map { user ->
            AdminUserListItem().apply {
                userId = user.userId
                userName = user.userName
                role = if (java.lang.Boolean.TRUE == user.isAdmin) "管理者" else "一般"
                email = user.email
            }
        }

    open fun getProfile(userId: Int): AuthUserEntity {
        val profile = this.authDao.selectByUserId(userId)
            ?: throw BusinessException(CommonErrors.SQL_SELECT, "ユーザー")
        profile.passwordHash = null
        return profile
    }

    open fun validateLoginHistory(history: AuthLoginHistoryEntity) {
        if (history.logoutDate != null) {
            throw BusinessException(CommonErrors.ALREADY_LOGOUT)
        }
        val loginDate = history.loginDate
        if (loginDate != null &&
            loginDate.plusMonths(TOKEN_EXPIRE_MONTHS.toLong()).isBefore(LocalDateTime.now())
        ) {
            throw BusinessException(CommonErrors.EXPIRE_DATE, "セッションの有効期限が切れています")
        }
    }

    open fun findUserBySessionId(sessionId: String?): AuthUserEntity {
        val history = this.historyDao.selectBySessionId(sessionId)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "履歴")
        validateLoginHistory(history)
        val userId = history.userId ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー")
        return this.findUserUserId(userId)
    }

    open fun validateToken(authHeader: String?): HasSessionResponse {
        val response = HasSessionResponse()
        response.isLogin = false

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return response
        }

        val token = authHeader.substring(7)
        try {
            val claims: Claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(settings.tokenSecretBytes))
                .build()
                .parseSignedClaims(token)
                .payload
            val sessionId = claims.get("sessionID", String::class.java)
            this.findUserBySessionId(sessionId)
            response.isLogin = true
        } catch (_: Exception) {
            response.isLogin = false
        }

        return response
    }

    open fun validateAdminToken(authHeader: String?): Boolean {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false
        }
        val token = authHeader.substring(7)
        return try {
            val claims: Claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(settings.tokenSecretBytes))
                .build()
                .parseSignedClaims(token)
                .payload
            val sessionId = claims.get("sessionID", String::class.java)
            val user = this.findUserBySessionId(sessionId)
            java.lang.Boolean.TRUE == user.isAdmin
        } catch (_: Exception) {
            false
        }
    }

    open fun findUserUserId(userId: Int): AuthUserEntity =
        this.authDao.selectLoginUserById(userId)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー")

    open fun getSignupInfo(key: String?): AuthSignupEntity {
        val signup = this.authDao.selectSignupById(key)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "Signup")
        if (java.lang.Boolean.TRUE != signup.enabled) {
            throw BusinessException(CommonErrors.INVALIDATE_KEY)
        }
        val createdAt = signup.createdAt
        if (createdAt == null || createdAt.plusDays(1).isBefore(LocalDateTime.now())) {
            throw BusinessException(CommonErrors.EXPIRE_DATE)
        }
        return signup
    }

    open fun logout(sessionId: String?) {
        val history = AuthLoginHistoryEntity()
        history.sessionId = sessionId ?: ""
        history.logoutDate = LocalDateTime.now()
        this.historyDao.updateLogoutDate(history)
    }

    open fun signup2(key: String?, password: String?, userName: String?): SignupCreate2Json {
        val signup = this.getSignupInfo(key)
        val email = signup.email
        val hash = this.createPasswordHash(password, settings.salt)
        val users = AuthUserEntity()
        users.userId = this.authDao.nextUserId()
        users.userName = userName
        users.passwordHash = hash
        users.email = email
        users.isAdmin = false

        if (0 < this.authDao.countEmailFromUser(email)) {
            throw BusinessException(CommonErrors.ALREADY_USE, "メールアドレス")
        }
        if (this.authDao.insert(users) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "ユーザー")
        }

        signup.signupKey = key ?: ""
        signup.enabled = false
        if (this.authDao.updateDisableSignup(signup) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "Signup")
        }

        val result = SignupCreate2Json()
        result.hash = hash
        users.passwordHash = null
        result.users = users
        return result
    }

    open fun createPasswordHash(password: String?, salt: String?): String =
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest((salt + password + settings.pepper).toByteArray(StandardCharsets.UTF_8))
            val sb = StringBuilder()
            for (d in bytes) {
                sb.append(String.format("%02X", d))
            }
            sb.toString()
        } catch (ex: NoSuchAlgorithmException) {
            throw BusinessException(CommonErrors.CREATE_PASSWORD, ex)
        }

    open fun resetPassword(key: String?, password: String?) {
        val resetPassword = this.resetPasswordGet(key)
        val email = resetPassword.email
        val users = this.authDao.selectLoginUserByEmail(email)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー")
        val hash = this.createPasswordHash(password, settings.salt)
        users.passwordHash = hash
        if (this.authDao.updatePassword(users) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "ユーザー")
        }

        resetPassword.resetKey = key ?: ""
        resetPassword.enabled = false
        if (this.authDao.updateDisableReset(resetPassword) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "リセット情報")
        }
    }

    open fun createResetPasswordKey(emailAddress: String?): String {
        if (this.authDao.countEmailFromUser(emailAddress) == 0) {
            throw BusinessException(CommonErrors.SQL_SELECT, "E-メール")
        }

        val resetPasswordKey = generateSecureAlphanumeric(20)
        val resetPassword = AuthResetPasswordEntity()
        resetPassword.email = emailAddress
        resetPassword.resetKey = resetPasswordKey
        resetPassword.createdAt = LocalDateTime.now()
        resetPassword.enabled = true
        if (this.authDao.insertResetPassword(resetPassword) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "Signup")
        }

        return resetPasswordKey
    }

    open fun createSignupKey(emailAddress: String?): String {
        val signupKey = generateSecureAlphanumeric(20)
        if (0 < this.authDao.countEmailFromUser(emailAddress)) {
            throw BusinessException(CommonErrors.ALREADY_USE, "メールアドレス")
        }

        val signup = AuthSignupEntity()
        signup.email = emailAddress
        signup.signupKey = signupKey
        signup.createdAt = LocalDateTime.now()
        signup.enabled = true
        if (this.authDao.insertSignup(signup) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "Signup")
        }
        return signupKey
    }

    open fun resetPasswordGet(key: String?): AuthResetPasswordEntity {
        val resetPassword = this.authDao.selectResetPasswordById(key)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "パスワード")
        if (java.lang.Boolean.TRUE != resetPassword.enabled) {
            throw BusinessException(CommonErrors.INVALIDATE_KEY)
        }
        val createdAt = resetPassword.createdAt
        if (createdAt == null || createdAt.plusDays(1).isBefore(LocalDateTime.now())) {
            throw BusinessException(CommonErrors.EXPIRE_DATE)
        }
        return resetPassword
    }

    open fun selectResetPassword(key: String?): AuthResetPasswordEntity? =
        this.authDao.selectResetPasswordById(key)

    open fun updateDisableReset(resetPassword: AuthResetPasswordEntity): Int =
        this.authDao.updateDisableReset(resetPassword)

    open fun updatePassword(users: AuthUserEntity): Int =
        this.authDao.updatePassword(users)

    open fun selectLoginUserByEmail(email: String?): AuthUserEntity? =
        this.authDao.selectLoginUserByEmail(email)

    open fun updateDisableSignup(signup: AuthSignupEntity): Int =
        this.authDao.updateDisableSignup(signup)

    open fun countEmail(email: String?): Int =
        this.authDao.countEmailFromUser(email)

    open fun insert(user: AuthUserEntity): Int =
        this.authDao.insert(user)

    open fun insertResetPassword(resetPassword: AuthResetPasswordEntity): Int =
        this.authDao.insertResetPassword(resetPassword)

    open fun insertSignup(signup: AuthSignupEntity): Int =
        this.authDao.insertSignup(signup)

    open fun nextId(): Int =
        this.authDao.nextUserId()

    open fun createPasswordHash(password: String?): String =
        this.createPasswordHash(password, settings.salt)

    open fun canLogin(users: AuthUserEntity?, passwordHash: String?) {
        if (users == null || passwordHash == null) {
            throw BusinessException(CommonErrors.LOGIN)
        }
        if (!this.checkPassword(users, passwordHash)) {
            throw BusinessException(CommonErrors.LOGIN)
        }
    }

    open fun login(users: AuthUserEntity, hash: String?): LoginResponse {
        canLogin(users, hash)

        val sessionId = UUID.randomUUID().toString()
        val expireDate = LocalDateTime.now().plusMonths(TOKEN_EXPIRE_MONTHS.toLong())
        val expiration = Date.from(expireDate.atZone(ZoneId.of("Asia/Tokyo")).toInstant())

        val token = Jwts.builder()
            .claim("sessionID", sessionId)
            .claim("userId", users.userId)
            .claim("userName", users.userName)
            .claim("isAdmin", users.isAdmin)
            .expiration(expiration)
            .signWith(Keys.hmacShaKeyFor(settings.tokenSecretBytes), Jwts.SIG.HS256)
            .compact()

        val history = AuthLoginHistoryEntity()
        history.sessionId = sessionId ?: ""
        history.userId = users.userId
        history.loginDate = LocalDateTime.now()
        this.historyDao.insert(history)

        users.passwordHash = null
        val result = LoginResponse()
        result.users = users
        result.token = token
        result.expireDate = expireDate

        return result
    }

    open fun selectLoginUserById(userId: Int): AuthUserEntity? =
        authDao.selectLoginUserById(userId)

    open fun selectSignupEmail(email: String?): AuthSignupEntity? =
        this.authDao.selectSignupById(email)

    open fun checkPassword(user: AuthUserEntity?, hash: String?): Boolean {
        val storedHash = user?.passwordHash ?: return false
        if (hash == null) {
            return false
        }
        return MessageDigest.isEqual(
            hash.toByteArray(StandardCharsets.UTF_8),
            storedHash.toByteArray(StandardCharsets.UTF_8),
        )
    }

    open fun deleteUser(userId: Int) {
        val users = AuthUserEntity()
        users.userId = userId
        if (authDao.deleteUser(users) != 1) {
            throw BusinessException(CommonErrors.SQL_DELETE, "ユーザー")
        }
    }

    open fun editPassword(password: String?, userId: Int) {
        val users = AuthUserEntity()
        users.userId = userId
        users.passwordHash = this.createPasswordHash(password, settings.salt)

        if (authDao.updatePassword(users) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報")
        }
    }

    open fun editUser(userId: Int, userName: String?, email: String?) {
        val users = AuthUserEntity()
        users.userId = userId
        users.userName = userName
        users.email = email

        if (authDao.updateBasic(users) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報")
        }
    }

    open fun updateIsAdmin(isAdmin: Boolean, user: AuthUserEntity) {
        user.isAdmin = isAdmin
        if (authDao.updateIsAdmin(user) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報")
        }
    }

    open fun updateIsAdmin(isAdmin: Boolean, userId: Int) {
        val user = AuthUserEntity()
        user.userId = userId
        user.isAdmin = isAdmin
        if (authDao.updateIsAdmin(user) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "ユーザー情報")
        }
    }

    open fun addUser(password: String?, userName: String?, email: String?, isAdmin: Boolean) {
        val hash = this.createPasswordHash(password, settings.salt)
        val users = AuthUserEntity()
        users.userId = authDao.nextUserId()
        users.userName = userName
        users.passwordHash = hash
        users.email = email
        users.isAdmin = isAdmin

        if (authDao.insert(users) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "ユーザー情報")
        }
    }

    open fun getLoginUrl(userId: Int, hostname: String?): LoginUrlResponse =
        getLoginUrl(userId, hostname, hostname, null)

    open fun getLoginUrl(
        userId: Int,
        hostname: String?,
        ipHostname: String?,
        localIp: String?,
    ): LoginUrlResponse {
        val user = authDao.selectLoginUserById(userId)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー")
        val hash = user.passwordHash
        val path = settings.autoLoginPath
        val url = (ipHostname ?: hostname) + path + "?u=" + userId + "&h=" + hash

        val result = LoginUrlResponse()
        result.url = url
        result.ipUrl = url
        result.localUrl = hostname + path + "?u=" + userId + "&h=" + hash
        result.ip = localIp

        return result
    }

    companion object {
        const val TOKEN_EXPIRE_MONTHS: Int = 1

        private val SECURE_RANDOM = SecureRandom()
        private val ALPHANUMERIC_CHARS =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray()

        private fun generateSecureAlphanumeric(count: Int): String {
            val buffer = CharArray(count)
            for (i in 0 until count) {
                buffer[i] = ALPHANUMERIC_CHARS[SECURE_RANDOM.nextInt(ALPHANUMERIC_CHARS.size)]
            }
            return String(buffer)
        }

        private fun <T> createDao(domaConfig: Config, implClassName: String, expectedType: Class<T>): T {
            val implClass = Class.forName(implClassName)
            val instance = implClass.getConstructor(Config::class.java).newInstance(domaConfig)
            return expectedType.cast(instance)
        }
    }
}
