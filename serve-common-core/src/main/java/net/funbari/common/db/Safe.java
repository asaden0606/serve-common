package net.funbari.common.db;

import java.time.LocalDate;
import java.util.StringJoiner;

public class Safe {
    public static String val(LocalDate inDate) {
        if (inDate == null) {
            return "null";
        }

        return val(inDate.toString());
    }

    public static String val(Integer[] inObj) {
        if (inObj == null) {
            return "null";
        }

        return arrayValue(inObj, "array [", "]");
    }

    public static String val(Float[] inValue) {
        if (inValue == null || inValue.length == 0) {
            return "null";
        }

        return arrayValue(inValue, "Array[", "]::real[]");
    }

    public static String val(Integer inValue) {
        return scalarValue(inValue);
    }

    public static String val(Float inValue) {
        return scalarValue(inValue);
    }

    public static String val(Long inValue) {
        return scalarValue(inValue);
    }

    public static String val(Double inValue) {
        return scalarValue(inValue);
    }

    public static String val(String inString) {
        if (inString == null) {
            return "null";
        }

        return "'" + removeQuotes(inString) + "'";
    }

    private static String scalarValue(Number inValue) {
        return inValue == null ? "null" : val(inValue.toString());
    }

    private static String arrayValue(Object[] values, String prefix, String suffix) {
        StringJoiner result = new StringJoiner(",", prefix, suffix);
        for (Object value : values) {
            result.add(String.valueOf(value));
        }

        return result.toString();
    }

    public static String exp(Integer inVal) {
        return scalarExpression(inVal);
    }

    public static String exp(Long inVal) {
        return scalarExpression(inVal);
    }

    public static String exp(Double inVal) {
        return scalarExpression(inVal);
    }

    public static String exp(String inString) {
        if (inString == null) {
            return null;
        }

        return removeQuotes(inString);
    }

    private static String scalarExpression(Number inValue) {
        return inValue == null ? null : exp(inValue.toString());
    }

    private static String removeQuotes(String value) {
        return value.replace("'", "");
    }
}
