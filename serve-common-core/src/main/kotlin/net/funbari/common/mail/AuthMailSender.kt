package net.funbari.common.mail

/**
 * 認証メール送信インタフェース（新規登録・パスワードリセット）。
 */
interface AuthMailSender {
    fun sendCreate1(hostname: String, signupKey: String, emailAddress: String)

    fun sendResetPassword(hostname: String, resetKey: String, emailAddress: String)
}
