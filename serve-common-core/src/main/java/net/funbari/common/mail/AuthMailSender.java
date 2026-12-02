package net.funbari.common.mail;

/**
 * 認証メール送信インタフェース（新規登録・パスワードリセット）。
 */
public interface AuthMailSender {
    void sendCreate1(String hostname, String signupKey, String emailAddress);

    void sendResetPassword(String hostname, String resetKey, String emailAddress);
}
