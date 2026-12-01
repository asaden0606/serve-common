package net.funbari.common.mail;

import java.util.Date;
import java.util.Properties;

import javax.mail.AuthenticationFailedException;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.SendFailedException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.MimeMessage;

public class JavaMailSender {
    private static class PassAuther extends Authenticator {
        private final String userName;
        private final String password;

        PassAuther(String userName, String password) {
            this.userName = userName;
            this.password = password;
        }

        @Override
        public PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(userName, password);
        }
    }

    private final String hostName;
    private final int port;
    private final String userName;
    private final String password;
    private final boolean ssl;
    private final String fromAddress;

    public JavaMailSender(
            String host,
            int port,
            String userName,
            String passwd,
            boolean ssl,
            String fromAddress) {
        this.hostName = host != null ? host : "mail.asahi-net.or.jp";
        this.port = port > 0 ? port : 465;
        this.userName = userName != null ? userName : "";
        this.password = passwd != null ? passwd : "";
        this.ssl = ssl;
        this.fromAddress = fromAddress != null
                ? fromAddress
                : (userName != null && userName.contains("@")
                        ? userName
                        : (userName != null && !userName.isEmpty() ? userName + "@asahi-net.or.jp" : ""));
    }

    public JavaMailSender(
            String host,
            int port,
            String userName,
            String passwd,
            boolean ssl) {
        this(host, port, userName, passwd, ssl, null);
    }

    public JavaMailSender(
            String host,
            String userName,
            String passwd) {
        this(host, 465, userName, passwd, true);
    }

    public String getHostName() {
        return hostName;
    }

    public int getPort() {
        return port;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }

    public boolean isSsl() {
        return ssl;
    }

    public String getFromAddress() {
        return fromAddress;
    }

    public void send(JavaMail mail)
            throws MessagingException, AuthenticationFailedException, SendFailedException {
        if (mail.getFrom() == null || mail.getToLength() == 0) {
            throw new SendFailedException("必要なパラメータがありません");
        }
        var toList = mail.getToArray();
        var ccList = mail.getCcArray();
        var bccList = mail.getBccArray();

        var props = createSessionProperties();

        var auther = new PassAuther(userName, password);
        var session = Session.getDefaultInstance(props, auther);

        var mimeMessage = new MimeMessage(session);

        if (mail.isHtmlProtocol()) {
            mimeMessage.setHeader("Content-Type", "text/html; charset=iso-2022-jp");
        }

        mimeMessage.setFrom(mail.getFrom());
        mimeMessage.setRecipients(Message.RecipientType.TO, toList);
        if (ccList != null && 0 < ccList.length) {
            mimeMessage.setRecipients(Message.RecipientType.CC, ccList);
        }
        if (bccList != null && 0 < bccList.length) {
            mimeMessage.setRecipients(Message.RecipientType.BCC, bccList);
        }
        if (mail.getSubject() != null) {
            mimeMessage.setSubject(mail.getSubject(), "iso-2022-jp");
        }
        if (mail.isHtmlProtocol()) {
            mimeMessage.setContent(mail.getMessage(), "text/html; charset=iso-2022-jp");
        } else {
            mimeMessage.setText(mail.getMessage(), "iso-2022-jp");
        }

        mimeMessage.setSentDate(new Date());

        Transport.send(mimeMessage);
    }

    public Properties createSessionProperties() {
        var props = new Properties();
        props.setProperty("mail.transport.protocol", "smtp");
        props.setProperty("mail.smtp.host", hostName);
        props.setProperty("mail.smtp.port", String.valueOf(port));
        props.setProperty("mail.host", hostName);
        props.setProperty("mail.smtp.connectiontimeout", "60000");
        props.setProperty("mail.smtp.timeout", "60000");
        props.setProperty("mail.smtp.auth", "true");

        if (ssl || port == 465) {
            props.setProperty("mail.smtp.ssl.enable", "true");
            props.setProperty("mail.smtp.socketFactory.port", String.valueOf(port));
            props.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.setProperty("mail.smtp.socketFactory.fallback", "false");
        } else if (port == 587) {
            props.setProperty("mail.smtp.starttls.enable", "true");
        }

        return props;
    }
}
