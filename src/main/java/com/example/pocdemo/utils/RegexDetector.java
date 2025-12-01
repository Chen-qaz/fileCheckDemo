package com.example.pocdemo.utils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 *
 *文件安全等级判定工具类 -被引入方法
 * @author Chen
 */
public class RegexDetector {

    public static boolean detectByRegex(String text, List<String> regexList, int minHitCount) {
        int hitCount = 0;
        for (String regex : regexList) {
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            Matcher matcher = pattern.matcher(text);
            while (matcher.find()) {
                hitCount++;
                if (hitCount >= minHitCount) {
                    return true;
                }
            }
        }
        return false;
    }
}
