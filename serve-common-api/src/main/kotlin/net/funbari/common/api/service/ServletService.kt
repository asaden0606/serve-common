package net.funbari.common.api.service

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import jakarta.servlet.http.HttpServletRequest
import net.funbari.common.auth.service.AuthService
import net.funbari.common.constant.CommonErrors
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.exceptions.BusinessException
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.glassfish.jersey.media.multipart.FormDataContentDisposition
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardOpenOption
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Objects
import java.util.UUID

open class ServletService(
    private val authService: AuthService?,
    tokenSecretBytes: ByteArray,
    open val clientUrl: String?
) {
    private val tokenSecretBytes: ByteArray = Objects.requireNonNull(tokenSecretBytes, "tokenSecretBytes must not be null")

    companion object {
        private val log: Logger = LogManager.getLogger(ServletService::class.java)
        private val CURRENT_DATE_DTF: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
        const val MAX_FILE_SIZE: Long = 10 * 1024 * 1024L
        private val ALLOWED_EXTENSIONS: Set<String> = setOf(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".pdf", ".txt", ".csv"
        )

        @JvmStatic
        fun resolveLocalIpAddress(): String {
            try {
                val interfaces = NetworkInterface.getNetworkInterfaces()
                var fallbackIp: String? = null
                while (interfaces != null && interfaces.hasMoreElements()) {
                    val iface = interfaces.nextElement()
                    if (iface.isLoopback || !iface.isUp || iface.isVirtual) continue
                    val name = iface.name.lowercase()
                    val displayName = iface.displayName.lowercase()
                    if (name.contains("vmnet") || name.contains("vbox") || name.contains("docker") || name.contains("wsl")
                        || displayName.contains("vmware") || displayName.contains("virtual") || displayName.contains("hyper-v")
                    ) {
                        continue
                    }
                    val addresses = iface.inetAddresses
                    while (addresses.hasMoreElements()) {
                        val addr = addresses.nextElement()
                        if (addr is Inet4Address && !addr.isLoopbackAddress) {
                            val ip = addr.hostAddress
                            if (ip.startsWith("192.168.")) {
                                return ip
                            }
                            if (fallbackIp == null) {
                                fallbackIp = ip
                            }
                        }
                    }
                }
                if (fallbackIp != null) {
                    return fallbackIp
                }
                val localHost = InetAddress.getLocalHost()
                if (localHost != null && !localHost.isLoopbackAddress) {
                    return localHost.hostAddress
                }
            } catch (ex: Exception) {
                log.warn("Failed to resolve local IP address, falling back to 127.0.0.1", ex)
            }
            return "127.0.0.1"
        }
    }

    open fun getHostname(request: HttpServletRequest?): String {
        val url = this.clientUrl
        if (!url.isNullOrBlank()) {
            return url
        }
        if (request != null && !request.serverName.isNullOrBlank()) {
            val serverName = request.serverName
            if ("localhost" == serverName) {
                return "http://localhost:3001"
            }
            val scheme = request.scheme ?: "http"
            val port = request.serverPort
            if (port == 80 || port == 443 || port <= 0) {
                return "$scheme://$serverName"
            }
            return "$scheme://$serverName:$port"
        }
        return "http://localhost:3001"
    }

    open fun getIpHostname(request: HttpServletRequest?): String {
        val ip = resolveLocalIpAddress()
        var port = 3001
        var scheme = "http"
        if (!this.clientUrl.isNullOrBlank()) {
            try {
                val uri = URI.create(this.clientUrl)
                if (uri.port > 0) {
                    port = uri.port
                } else if ("https".equals(uri.scheme, ignoreCase = true)) {
                    port = 443
                    scheme = "https"
                } else if ("http".equals(uri.scheme, ignoreCase = true)) {
                    port = 80
                }
            } catch (_: Exception) {
            }
        } else if (request != null) {
            if (request.scheme != null) {
                scheme = request.scheme
            }
            if (request.serverPort > 0) {
                port = request.serverPort
            }
        }
        if (port == 80 || port == 443) {
            return "$scheme://$ip"
        }
        return "$scheme://$ip:$port"
    }

    open fun createOutPath(fileDetail: FormDataContentDisposition): String {
        val name = File(fileDetail.fileName).name
        val dotIdx = name.lastIndexOf(".")
        if (dotIdx < 0) {
            throw BusinessException(CommonErrors.INVALID_DATA, "拡張子がありません")
        }
        val ext = name.substring(dotIdx).lowercase()
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw BusinessException(CommonErrors.INVALID_DATA, "許可されていないファイル形式です: $ext")
        }
        val upDir = LocalDate.now().format(CURRENT_DATE_DTF) + "/"
        val headText = UUID.randomUUID().toString()
        return upDir + headText + ext
    }

    open fun writeStreamFile(
        realPath: String,
        inputStream: InputStream?,
        fileDetail: FormDataContentDisposition?
    ): String? {
        if (inputStream == null || fileDetail == null || fileDetail.fileName == null || fileDetail.fileName.isEmpty()) {
            return null
        }
        try {
            val fileName = createOutPath(fileDetail)
            val targetPath = targetPath(realPath, fileName)
            Files.newOutputStream(
                targetPath,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            ).use { out ->
                val buf = ByteArray(8192)
                var total = 0L
                while (true) {
                    val n = inputStream.read(buf)
                    if (n == -1) break
                    total += n
                    if (total > MAX_FILE_SIZE) {
                        out.close()
                        Files.deleteIfExists(targetPath)
                        throw BusinessException(CommonErrors.INVALID_DATA, "ファイルサイズが上限（10MB）を超えています")
                    }
                    out.write(buf, 0, n)
                }
            }
            return fileName
        } catch (ex: IOException) {
            throw BusinessException(CommonErrors.FILE_WRITE, ex)
        }
    }

    open fun deleteFile(realPath: String, fileName: String?): Boolean {
        if (fileName.isNullOrBlank()) {
            return false
        }
        return try {
            val target = targetPath(realPath, fileName)
            Files.deleteIfExists(target)
        } catch (_: Exception) {
            false
        }
    }

    private fun targetPath(realPath: String, fileName: String): Path {
        try {
            val uploadDir = realPath + File.separator + "uploads"
            val uploadDirPath = Paths.get(uploadDir).toAbsolutePath().normalize()

            if (!Files.exists(uploadDirPath)) {
                Files.createDirectories(uploadDirPath)
            }

            val targetPath = uploadDirPath.resolve(fileName).normalize()
            if (!targetPath.startsWith(uploadDirPath)) {
                throw BusinessException(CommonErrors.INVALID_DATA, "不正な保存先パスです")
            }
            if (targetPath.parent != null && !Files.exists(targetPath.parent)) {
                Files.createDirectories(targetPath.parent)
            }
            return targetPath
        } catch (ex: IOException) {
            throw BusinessException(CommonErrors.FILE_OPEN, ex)
        }
    }

    open fun logout(request: HttpServletRequest) {
        val token = this.getSessionId(request)
        this.authService?.logout(token)
    }

    private fun getSessionId(request: HttpServletRequest?): String? {
        if (request == null) return null
        val authHeader = request.getHeader("Authorization")

        val token: String? = if (authHeader != null && authHeader.lowercase().startsWith("bearer ")) {
            authHeader.substring(7).trim()
        } else {
            request.getHeader("X-Auth-Token")
        }

        if (token.isNullOrEmpty()) {
            return null
        }

        return try {
            val claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(tokenSecretBytes))
                .build()
                .parseSignedClaims(token)
                .payload

            claims.get("sessionID", String::class.java)
        } catch (_: Exception) {
            null
        }
    }

    open fun getUser(request: HttpServletRequest?): AuthUserEntity? {
        val sessionId = this.getSessionId(request)
        return this.authService?.findUserBySessionId(sessionId)
    }

    open fun requireOwnerOrAdmin(
        request: HttpServletRequest?,
        ownerUserId: Int?,
        message: String
    ): AuthUserEntity {
        val user = this.getUser(request)
        if (user == null || (user.isAdmin != true
                && (ownerUserId == null || user.userId != ownerUserId))
        ) {
            throw BusinessException(CommonErrors.CHECK, message)
        }
        return user
    }
}
