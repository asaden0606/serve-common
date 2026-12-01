package net.funbari.common.exceptions;

import java.text.MessageFormat;

public class BusinessException extends RuntimeException {
    private final ErrorCode error;
    private final Object[] args;

    public BusinessException(ErrorCode error) {
        super(error.getMessage());
        this.error = error;
        this.args = new Object[0];
    }

    public BusinessException(ErrorCode error, Object... args) {
        super(formatMessage(error.getMessage(), args));
        this.error = error;
        this.args = args != null ? args : new Object[0];
    }

    public BusinessException(ErrorCode error, Throwable cause) {
        super(error.getMessage(), cause);
        this.error = error;
        this.args = new Object[0];
    }

    public BusinessException(ErrorCode error, Throwable cause, Object... args) {
        super(formatMessage(error.getMessage(), args), cause);
        this.error = error;
        this.args = args != null ? args : new Object[0];
    }

    private static String formatMessage(String baseMessage, Object[] args) {
        if (args == null || args.length == 0) {
            return baseMessage;
        }

        StringBuilder sb = new StringBuilder(baseMessage);
        sb.append("。パラメータ＝");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append("、");
            }
            sb.append("{").append(i).append("}");
        }
        return MessageFormat.format(sb.toString(), args);
    }

    public ErrorCode getError() {
        return error;
    }

    public Object[] getArgs() {
        return args;
    }
}
