package com.minh.utils;

import com.minh.constants.Constants;
import com.minh.exception.BusinessException;
import com.minh.exception.ConstructorException;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.regex.Pattern;

@Log4j2
public final class StringUtil {

    /* always at the bottom */
    private StringUtil() {
        throw new ConstructorException();
    }

    public static boolean isNumeric(String strNum) {
        return strNum.matches("-?\\d+(\\.\\d+)?");
    }

    public static String trim(String val, String defaultValue) {
        return StringUtils.isNotBlank(val) ? val.trim() : defaultValue;
    }

    private static String normalizeString(String val) {
        return val.replaceAll(Constants.SPECIAL_CHARACTERS, "\\\\$0");
    }

    public static String trim(String val) {
        return trim(val, StringUtils.EMPTY);
    }

    public static String normalize(String val) {
        return normalizeString(trim(val, StringUtils.EMPTY));
    }

    public static String camelToSnake(String str) {
        StringBuilder result = new StringBuilder();
        char c = str.charAt(0);
        result.append(Character.toLowerCase(c));

        for (int i = 1; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (Character.isUpperCase(ch)) {
                result.append('_');
                result.append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    public static String validate(String str, String regexFormat, String msgErr) {
        str = str.trim();
        if (!Pattern.matches(regexFormat, str)) {
            throw new BusinessException(msgErr);
        }
        return str;
    }

    public static String generateRandomString(int length) {
        return RandomStringUtils.random(length, Constants.CHARACTERS);
    }

    public static String generateRandomCodeOrSerial(String prefix, int postfixLength) {
        Long timestamp = LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli();
        return prefix + RandomStringUtils.random(postfixLength, timestamp.toString());
    }

}
