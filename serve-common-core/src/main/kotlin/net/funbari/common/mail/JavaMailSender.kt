package net.funbari.common.mail

import java.util.Date
import java.util.Properties
import javax.mail.AuthenticationFailedException
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.MessagingException
import javax.mail.PasswordAuthentication
import javax.mail.SendFailedException
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.MimeMessage

open class JavaMailSender(
    host: String?,
    port: Int,
    userName: String?,
    passwd: String?,
    val isSsl: Boolean,
    fromAddress: String?
) {
    private class PassAuther(
        private val userName: String,
        private val password: String
    ) : Authenticator() {
        override fun getPasswordAuthentication(): PasswordAuthentication {
            return PasswordAuthentication(userName, password)
        }
    }

    val hostName: String = host ?: "mail.asahi-net.or.jp"
    val port: Int = if (port > 0) port else 465
    val userName: String = userName ?: ""
    val password: String = passwd ?: ""
    val fromAddress: String = fromAddress
        ?: if (userName != null && userName.contains("@")) {
            userName
        } else if (!userName.isNullOrEmpty()) {
            "$userName@asahi-net.or.jp"
        } else {
            ""
        }

    constructor(
        host: String?,
        port: Int,
        userName: String?,
        passwd: String?,
        ssl: Boolean
    ) : this(host, port, userName, passwd, ssl, null)

    constructor(
        host: String?,
        userName: String?,
        passwd: String?
    ) : this(host, 465, userName, passwd, true)

    @Throws(MessagingException::class, AuthenticationFailedException::class, SendFailedException::class)
    open fun send(mail: JavaMail) {
        if (mail.from == null || mail.toLength == 0) {
            throw SendFailedException("必要なパラメータがありません")
        }
        val toList = mail.getToArray()
        val ccList = mail.getCcArray()
        val bccList = mail.getBccArray()

        val props = createSessionProperties()

        val auther = PassAuther(userName, password)
        val session = Session.getDefaultInstance(props, auther)

        val mimeMessage = MimeMessage(session)

        if (mail.isHtmlProtocol) {
            mimeMessage.setHeader("Content-Type", "text/html; charset=iso-2022-jp")
        }

        mimeMessage.setFrom(mail.from)
        mimeMessage.setRecipients(Message.RecipientType.TO, toList)
        if (ccList.isNotEmpty()) {
            mimeMessage.setRecipients(Message.RecipientType.CC, ccList)
        }
        if (bccList.isNotEmpty()) {
            mimeMessage.setRecipients(Message.RecipientType.BCC, bccList)
        }
        if (mail.subject != null) {
            mimeMessage.setSubject(mail.subject, "iso-2022-jp")
        }
        if (mail.isHtmlProtocol) {
            mimeMessage.setContent(mail.message, "text/html; charset=iso-2022-jp")
        } else {
            mimeMessage.setText(mail.message, "iso-2022-jp")
        }

        mimeMessage.sentDate = Date()

        Transport.send(mimeMessage)
    }

    open fun createSessionProperties(): Properties {
        val props = Properties()
        props.setProperty("mail.transport.protocol", "smtp")
        props.setProperty("mail.smtp.host", hostName)
        props.setProperty("mail.smtp.port", port.toString())
        props.setProperty("mail.host", hostName)
        props.setProperty("mail.smtp.connectiontimeout", "60000")
        props.setProperty("mail.smtp.timeout", "60000")
        props.setProperty("mail.smtp.auth", "true")

        if (isSsl || port == 465) {
            props.setProperty("mail.smtp.ssl.enable", "true")
            props.setProperty("mail.smtp.socketFactory.port", port.toString())
            props.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
            props.setProperty("mail.smtp.socketFactory.fallback", "false")
        } else if (port == 587) {
            props.setProperty("mail.smtp.starttls.enable", "true")
        }

        return props
    }
}
