package com.balance.util;

import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegexUtils {
    private static final String preRegex = "(?i)";

    @Deprecated
    private static String escape(String str) {
        boolean includePreRegex = Strings.CS.startsWith(str, preRegex);
        if (includePreRegex)
            str = Strings.CS.removeStart(str, preRegex);
        StringBuilder sb = new StringBuilder();
        for (char c : str.toCharArray()) {
            if ("[].{}()-@".indexOf(c) >= 0) {
                sb.append('\\');
            }
            sb.append(c);
        }
        String escaped = sb.toString();
        return includePreRegex ? preRegex + escaped : escaped;
    }

    public static String removeAll(String text, String regex) {
        return RegExUtils.removeAll(text, Pattern.quote(regex));
    }

    public static String replaceAll(String text, String regex, String replacement) {
        return RegExUtils.replaceAll(text, Pattern.quote(regex), Matcher.quoteReplacement(replacement));
    }

    public static String normalize(String text) {
        for (Map.Entry<String, String> entry : new LinkedMap<String, String>() {{
            put("&amp;", "&");
            put("&nbsp;", " ");
            put("[,]", StringUtils.EMPTY);
            put("[]", StringUtils.EMPTY);
            put("【】", StringUtils.EMPTY);
            put("()", StringUtils.EMPTY);
            put("（）", StringUtils.EMPTY);
            put("{}", StringUtils.EMPTY);
            put(" ／ ", "/");
            put(" ／", "/");
            put("／ ", "/");
            put(" / ", "/");
            put("/ ", "/");
            put(" /", "/");
            put("]", "] ");
        }}.entrySet()) {
            text = RegexUtils.replaceAll(text, entry.getKey(), entry.getValue());
        }
        return StringUtils.trim(
                RegExUtils.replaceAll(
                        StringUtils.normalizeSpace(text),
                        "\\.{2,}", "."));
    }
}
