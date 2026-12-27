package net.funbari.common.exceptions

import java.text.MessageFormat

open class BusinessException : RuntimeException {
    private val _error: ErrorCode
    open val error: ErrorCode
        get() = _error
    val args: Array<out Any?>

    constructor(error: ErrorCode) : super(error.message) {
        this._error = error
        this.args = emptyArray()
    }

    constructor(error: ErrorCode, vararg args: Any?) : super(formatMessage(error.message, args)) {
        this._error = error
        this.args = args
    }

    constructor(error: ErrorCode, cause: Throwable?) : super(error.message, cause) {
        this._error = error
        this.args = emptyArray()
    }

    constructor(error: ErrorCode, cause: Throwable?, vararg args: Any?) : super(
        formatMessage(error.message, args),
        cause
    ) {
        this._error = error
        this.args = args
    }

    companion object {
        private fun formatMessage(baseMessage: String, args: Array<out Any?>?): String {
            if (args == null || args.isEmpty()) {
                return baseMessage
            }

            val sb = StringBuilder(baseMessage)
            sb.append("。パラメータ＝")
            for (i in args.indices) {
                if (i > 0) {
                    sb.append("、")
                }
                sb.append("{").append(i).append("}")
            }
            return MessageFormat.format(sb.toString(), *args)
        }
    }
}
