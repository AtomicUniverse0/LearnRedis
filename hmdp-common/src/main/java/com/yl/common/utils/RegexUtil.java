package com.yl.common.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

public class RegexUtil {

    /**symotion-prefix);
     * 中国手机号
     * 可选以 +86 开头
     * 11 位
     * 第一位是1，第二位对应的似乎是运营商
     */
    private static String CN_PHONE_PATTERN_REGEX = "^(\\+?86)?[- ]?1[3-9]\\d{9}$";

    private static Pattern chPhonePattern = Pattern.compile(CN_PHONE_PATTERN_REGEX);

    public static boolean isLegalPhone(String phone){
        if(StringUtils.isEmpty(phone)){
            return false;
        }
        return chPhonePattern.matcher(phone).matches();
    }
}
