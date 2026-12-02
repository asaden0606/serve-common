package net.funbari.common.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;

/**
 * ある型から別の型へと変換する汎用ユーティリティクラス
 */
public class FormatUtils {
    private static final Logger logger = LogManager.getLogger(FormatUtils.class);

    public final static Pattern NULL_PATTERN = Pattern.compile("^‐+$|^-+$|^$");
    public final static Pattern NUMBER_PATTERN = Pattern.compile("\\d+");

    public static String escapeHTML(String inStr) {
        if (inStr == null) {
            return null;
        }
        inStr = inStr.replace("<", "＜");
        inStr = inStr.replace(">", "＞");
        return inStr;
    }

    public static void check(Object obj, String inName) {
        if (obj == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, inName);
        }
    }

    public static int def(Integer val, int defaultVal) {
        return val == null ? defaultVal : val;
    }

    public static boolean isWeekday(LocalDate inDate) {
        return inDate.getDayOfWeek() != DayOfWeek.SATURDAY
                && inDate.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    public static LocalDate parseDateMonthDay(String inDateText, String inDateFormat) {
        var dateFormat = DateTimeFormatter.ofPattern("yyyy/" + inDateFormat);
        var year = LocalDate.now().getYear();
        var date = LocalDate.parse(year + "/" + inDateText, dateFormat);
        if (LocalDate.now().compareTo(date) < 0) {
            return date.plusYears(-1);
        }
        return date;
    }

    /**
     * 全角文字を半角文字にするメソッド
     */
    public static String toHalfCharacter(String inText) {
        if (inText == null) {
            return null;
        }
        var sb = new StringBuilder();
        for (var i = 0; i < inText.length(); i++) {
            var c = inText.charAt(i);
            if ('ａ' <= c && c <= 'ｚ') {
                c = (char) (c - 'ａ' + 'a');
            } else if ('Ａ' <= c && c <= 'Ｚ') {
                c = (char) (c - 'Ａ' + 'A');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 浮動小数点をパーセント表記にするメソッド
     */
    public static String toPercentText(Float inValue) {
        if (inValue == null) {
            return null;
        }
        Float val = inValue * 100.0f;
        return String.format("%.1f", val) + '%';
    }

    public static Object[] toArrayObject(Collection<Object> inValues) {
        return inValues.toArray(Object[]::new);
    }

    public static String[] toArray(Collection<String> inValues) {
        return inValues.toArray(String[]::new);
    }

    public static List<String> toList(String[] inValues) {
        return new ArrayList<>(Arrays.asList(inValues));
    }

    public static Long parseLong(String inText) {
        if (FormatUtils.isNull(inText)) {
            return null;
        }
        try {
            return Long.valueOf(inText);
        } catch (Exception e) {
            logger.warn("", e);
            return null;
        }
    }

    public static Long dutty2Long(String inText) {
        try {
            DuttyParser parser = new DuttyParser(inText);
            return parser.toLong();
        } catch (Exception ex) {
            return null;
        }
    }

    public static Integer dutty2Int(String inText) {
        try {
            var parser = new DuttyParser(inText);
            return parser.toInteger();
        } catch (Exception ex) {
            return null;
        }
    }

    public static Float dutty2Float(String inText) {
        DuttyParser parser = new DuttyParser(inText);
        try {
            Float doubleResult = parser.toFloat();
            if (doubleResult != null) {
                return doubleResult;
            }
            Long longResult = parser.toLong();
            return longResult == null ? null : longResult.floatValue();
        } catch (Exception ex) {
            return null;
        }
    }

    public static Double dutty2Double(String inText) {
        var parser = new DuttyParser(inText);
        var doubleResult = parser.toDouble();
        if (doubleResult != null) {
            return doubleResult;
        }
        var longResult = parser.toLong();
        return longResult == null ? null : longResult.doubleValue();
    }

    public static Float toRatio(String inPercentText) {
        if (isNull(inPercentText)) {
            return null;
        }
        inPercentText = inPercentText.replace("%", "");
        Float parseValue = FormatUtils.parseFloat(inPercentText);
        if (parseValue == null) {
            return null;
        }
        return 0.01f * parseValue;
    }

    public static Double parseDouble(String inValue) {
        if (isNull(inValue)) {
            return null;
        }
        try {
            return Double.valueOf(inValue);
        } catch (Exception e) {
            logger.warn("", e);
            return null;
        }
    }

    public static Float parseFloat(String inValue) {
        if (isNull(inValue)) {
            return null;
        }
        try {
            return Float.valueOf(inValue);
        } catch (Exception e) {
            logger.warn("", e);
            return null;
        }
    }

    public static boolean isNull(String inValue) {
        if (inValue == null) {
            return true;
        }
        inValue = inValue.replace(" ", "");
        return NULL_PATTERN.matcher(inValue).find();
    }

    public static Integer parseInt(String inValue) {
        if (isNull(inValue)) {
            return null;
        }
        try {
            return Integer.valueOf(inValue);
        } catch (Exception e) {
            logger.warn("", e);
            return null;
        }
    }

    public static Boolean parseBoolean(String inValue) {
        if (isNull(inValue)) {
            return null;
        }
        try {
            return Boolean.parseBoolean(inValue);
        } catch (Exception e) {
            logger.warn("", e);
            return null;
        }
    }

    public static String format(String inBase, String... args) {
        if (inBase == null) {
            return null;
        }
        if (args == null || args.length == 0) {
            return inBase;
        }
        var result = inBase;
        for (var i = 0; i < args.length; i++) {
            var idx = "{" + i + "}";
            var val = args[i] == null ? "" : args[i];
            result = result.replace(idx, val);
        }
        return result;
    }
}

class DuttyParser {
    private String mBaseText;
    private long result;

    public static Pattern FLOAT_REGEX = Pattern.compile("([-]?[\\d]*\\.\\d*)");
    public static Pattern NUMERIC_REGEX = Pattern.compile("([-]?[\\d]+)");

    public DuttyParser(String inBaseText) {
        mBaseText = inBaseText;
        result = 1;
    }

    public void cleanDutty() {
        mBaseText = mBaseText.replace(",", "");

        if (mBaseText.contains("兆")) {
            result *= 1000000000000L;
            mBaseText = mBaseText.replace("兆", "");
        }

        if (mBaseText.contains("百万")) {
            result *= 1000000;
            mBaseText = mBaseText.replace("百万", "");
        }

        if (mBaseText.contains("万")) {
            result *= 10000;
            mBaseText = mBaseText.replace("万", "");
        }

        if (mBaseText.contains("千")) {
            result *= 1000;
            mBaseText = mBaseText.replace("千", "");
        }

        if (mBaseText.contains("億")) {
            result *= 100000000;
            mBaseText = mBaseText.replace("億", "");
        }
    }

    public Double toDouble() {
        if (FormatUtils.isNull(mBaseText)) {
            return null;
        }
        cleanDutty();
        Matcher match = FLOAT_REGEX.matcher(mBaseText);
        if (!match.find()) {
            return null;
        }
        Double parseValue = FormatUtils.parseDouble(match.group(1));
        return parseValue == null ? null : result * parseValue;
    }

    public Float toFloat() {
        if (FormatUtils.isNull(mBaseText)) {
            return null;
        }
        cleanDutty();
        Matcher match = FLOAT_REGEX.matcher(mBaseText);
        if (!match.find()) {
            return null;
        }
        Float parseValue = FormatUtils.parseFloat(match.group(1));
        return parseValue == null ? null : result * parseValue;
    }

    public Long toLong() {
        if (FormatUtils.isNull(mBaseText)) {
            return null;
        }
        cleanDutty();
        Matcher match = NUMERIC_REGEX.matcher(mBaseText);
        if (!match.find()) {
            return null;
        }
        Long parseValue = FormatUtils.parseLong(match.group(1));
        return parseValue == null ? null : result * parseValue;
    }

    public Integer toInteger() {
        if (FormatUtils.isNull(mBaseText)) {
            return null;
        }
        cleanDutty();
        Matcher match = NUMERIC_REGEX.matcher(mBaseText);
        if (!match.find()) {
            return null;
        }
        Integer parseValue = FormatUtils.parseInt(match.group(1));
        return parseValue == null ? null : (int) (result * parseValue);
    }
}
