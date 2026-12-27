package net.funbari.common.excel

/**
 * エクセルを操作する際に用いる座標クラス
 */
open class EPoint(
    @JvmField var X: Int,
    @JvmField var Y: Int
) {
    open fun add(inB: EPoint?): EPoint {
        if (inB == null) {
            return EPoint(this.X, this.Y)
        }
        return EPoint(this.X + inB.X, this.Y + inB.Y)
    }

    open fun plus(x: Int, y: Int): EPoint {
        return EPoint(this.X + x, this.Y + y)
    }

    open fun sub(inB: EPoint?): EPoint {
        if (inB == null) {
            return EPoint(this.X, this.Y)
        }
        return EPoint(this.X - inB.X, this.Y - inB.Y)
    }

    open fun sub(x: Int, y: Int): EPoint {
        return EPoint(this.X - x, this.Y - y)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other is EPoint) {
            return this.X == other.X && this.Y == other.Y
        }
        return false
    }

    override fun hashCode(): Int {
        return 31 * X + Y
    }

    override fun toString(): String {
        return "EPoint [X=$X, Y=$Y]"
    }
}
