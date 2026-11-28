package cn.scuec.icpc.common;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** 请求体参数的安全取值工具。 */
public final class Params {
    private Params() {}

    public static String str(Map<String, Object> m, String k) {
        Object v = m == null ? null : m.get(k);
        return v == null ? null : String.valueOf(v).trim();
    }

    public static String str(Map<String, Object> m, String k, String def) {
        String v = str(m, k);
        return v == null || v.isEmpty() ? def : v;
    }

    public static Long lng(Map<String, Object> m, String k) {
        String v = str(m, k);
        if (v == null || v.isEmpty()) return null;
        try { return Long.valueOf(v); } catch (Exception e) { return null; }
    }

    public static Long reqLng(Map<String, Object> m, String k, String label) {
        Long v = lng(m, k);
        if (v == null) throw new BusinessException(label + "不能为空");
        return v;
    }

    public static Integer integer(Map<String, Object> m, String k) {
        String v = str(m, k);
        if (v == null || v.isEmpty()) return null;
        try { return Integer.valueOf(v); } catch (Exception e) { return null; }
    }

    public static int intOr(Map<String, Object> m, String k, int def) {
        Integer v = integer(m, k);
        return v == null ? def : v;
    }

    public static BigDecimal dec(Map<String, Object> m, String k) {
        String v = str(m, k);
        if (v == null || v.isEmpty()) return null;
        try { return new BigDecimal(v); } catch (Exception e) { return null; }
    }

    public static BigDecimal decOrZero(Map<String, Object> m, String k) {
        BigDecimal v = dec(m, k);
        return v == null ? BigDecimal.ZERO : v;
    }

    public static LocalDate date(Map<String, Object> m, String k) {
        String v = str(m, k);
        if (v == null || v.isEmpty()) return null;
        try { return LocalDate.parse(v.length() > 10 ? v.substring(0, 10) : v); } catch (Exception e) { return null; }
    }

    public static LocalDateTime dt(Map<String, Object> m, String k) {
        String v = str(m, k);
        if (v == null || v.isEmpty()) return null;
        try {
            String s = v.replace(" ", "T");
            if (s.length() == 10) s += "T00:00:00";
            return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) { return null; }
    }

    public static boolean bool(Map<String, Object> m, String k) {
        String v = str(m, k);
        return v != null && ("true".equalsIgnoreCase(v) || "1".equals(v) || "是".equals(v));
    }
}
