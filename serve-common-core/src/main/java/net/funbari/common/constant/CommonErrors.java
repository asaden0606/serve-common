package net.funbari.common.constant;

import net.funbari.common.exceptions.ErrorCode;

public enum CommonErrors implements ErrorCode {
    PARAMETER("パラメータエラーです"),
    FORMAT("型エラーです"),
    CHECK("チェックに失敗しました。"),
    DIFFERENT_COUNT("数が不一致です"),
    DUPLICATE_DATA("データが重複してます"),
    OBJECT_NOT_FOUND("のオブジェクトが見つかりません"),
    ALREADY_LOGOUT("すでにログアウト済みです"),
    EXPIRE_DATE("有効期限が切れています"),
    OVER_LOGIN_COUNT("最大ログイン回数をオーバーしています"),
    INVALIDATE_KEY("そのキーは無効です"),
    INVALID_DATA("無効なデータです"),
    ALREADY_USE("そのデータは既に使われています"),
    CREATE_PASSWORD("パスワード作成処理に失敗しました"),
    LOGIN("ユーザーID or パスワードが異なります"),
    GET_OVER_COUNT("最大取得カウントを超えました"),
    SQL_SELECT("SQLの取得に失敗しました"),
    SQL_INSERT("SQLの追加に失敗しました"),
    SQL_UPDATE("SQLの更新に失敗しました"),
    SQL_DELETE("SQLの削除に失敗しました"),
    SEND_MAIL("メールの送信に失敗しました"),
    ENCODING("エンコーディングできませんでした"),
    ENCRYPTED("暗号化できませんでした"),
    DECRYPTED("復号化できませんでした"),
    FILE_OPEN("ファイルが開けませんでした"),
    FILE_NOT_FOUND("ファイルが見つかりませんでした"),
    FILE_READ("ファイルが読み込めませんでした"),
    FILE_WRITE("ファイルが書き込みできませんでした"),
    STREAM_READ("ストリームが読み込めませんでした"),
    STREAM_WRITE("ストリームが書き込みできませんでした"),
    STREAM_CLOSE("ストリームを閉じられませんでした");

    private final String msg;

    CommonErrors(String msg) {
        this.msg = msg;
    }

    @Override
    public String getCode() {
        return this.name();
    }

    @Override
    public String getMessage() {
        return msg;
    }
}
