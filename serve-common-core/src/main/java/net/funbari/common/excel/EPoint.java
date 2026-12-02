package net.funbari.common.excel;

/**
 * エクセルを操作する際に用いる座標クラス
 */
public class EPoint {
    public int X;
    public int Y;

    public EPoint(int x, int y) {
        X = x;
        Y = y;
    }

    public EPoint add(EPoint inB) {
        if (inB == null) {
            return new EPoint(this.X, this.Y);
        }
        return new EPoint(this.X + inB.X, this.Y + inB.Y);
    }

    public EPoint plus(int x, int y) {
        return new EPoint(this.X + x, this.Y + y);
    }

    public EPoint sub(EPoint inB) {
        if (inB == null) {
            return new EPoint(this.X, this.Y);
        }
        return new EPoint(this.X - inB.X, this.Y - inB.Y);
    }

    public EPoint sub(int x, int y) {
        return new EPoint(this.X - x, this.Y - y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof EPoint other) {
            return this.X == other.X && this.Y == other.Y;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return 31 * X + Y;
    }

    @Override
    public String toString() {
        return "EPoint [X=" + X + ", Y=" + Y + "]";
    }
}
