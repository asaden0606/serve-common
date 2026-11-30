package net.funbari.common.db;

import java.sql.Array;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * ResultSetのラッパークラス
 *

 *
 */
public class SetWrapper {
	private final Map<String, Object> vals;

	/**
	 * コンストラクタ
	 *
	 * @param inResult
	 *            値が格納されたクラス
	 */
	public SetWrapper(Map<String, Object> vals) {
		this.vals = vals;
	}

	private <T> T getValue(String columnName, Class<T> type) {
		if (!vals.containsKey(columnName)) {
			return null;
		}
		return type.cast(vals.get(columnName));
	}

	/**
	 * 時刻取得メソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 時刻
	 */
	public LocalDate getDate(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof LocalDate ld) {
			return ld;
		}
		if (val instanceof Date d) {
			return d.toLocalDate();
		}
		if (val instanceof Timestamp ts) {
			return ts.toLocalDateTime().toLocalDate();
		}
		if (val instanceof LocalDateTime ldt) {
			return ldt.toLocalDate();
		}
		try {
			return LocalDate.parse(val.toString());
		} catch (Exception e) {
			return null;
		}
	}

	public LocalDateTime getTimestamp(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof LocalDateTime ldt) {
			return ldt;
		}
		if (val instanceof Timestamp ts) {
			return ts.toLocalDateTime();
		}
		if (val instanceof Date d) {
			return d.toLocalDate().atStartOfDay();
		}
		if (val instanceof LocalDate ld) {
			return ld.atStartOfDay();
		}
		try {
			return LocalDateTime.parse(val.toString());
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 配列取得メソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 配列
	 */
	public Integer[] getIntArray(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof Integer[] ia) {
			return ia;
		}
		if (val instanceof Array arr) {
			try {
				return (Integer[]) arr.getArray();
			} catch (SQLException ex) {
				throw new RuntimeException(ex);
			}
		}
		try {
			Array arr = getValue(inColumnName, Array.class);
			return arr == null ? null : (Integer[]) arr.getArray();
		} catch (SQLException ex) {
			throw new RuntimeException(ex);
		}
	}

	/**
	 * Boolean取得メソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 取得した値
	 */
	public Boolean getBoolean(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof Boolean b) {
			return b;
		}
		if (val instanceof Number n) {
			return n.intValue() != 0;
		}
		return Boolean.valueOf(val.toString());
	}

	/**
	 * String取得メソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 取得した値
	 */
	public String getString(String inColumnName) {
		Object val = vals.get(inColumnName);
		return val == null ? null : String.valueOf(val);
	}

	/**
	 * Long型で取得するメソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 取得した値
	 */
	public Long getLong(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.valueOf(val.toString());
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Integer型で取得するメソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 取得した値
	 */
	public Integer getInteger(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.valueOf(val.toString());
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Double型で取得するメソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 取得した値
	 */
	public Double getDouble(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof Number n) {
			return n.doubleValue();
		}
		try {
			return Double.valueOf(val.toString());
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Float型で取得するメソッド
	 *
	 * @param inColumnName
	 *            カラム名
	 * @return 取得した値
	 */
	public Float getFloat(String inColumnName) {
		Object val = vals.get(inColumnName);
		if (val == null) {
			return null;
		}
		if (val instanceof Number n) {
			return n.floatValue();
		}
		try {
			return Float.valueOf(val.toString());
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 終了するメソッド
	 */
	public void close() {

	}
}
