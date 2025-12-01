package com.example.pocdemo.utils;

import com.github.houbb.opencc4j.util.ZhConverterUtil;

import java.util.List;
import java.util.regex.Pattern;
/**
 *返回是否匹配上关键词
 * @author Chen
 */
public class KeywordDetector {
    public static boolean detectKeywords(String text, List<List<String>> keywords, int maxGap) {
        // 繁简转换
        String textSimplified = ZhConverterUtil.toSimple(text);
        String textTraditional = ZhConverterUtil.toTraditional(text);

        for (List<String> group : keywords) {
            StringBuilder regex = new StringBuilder();
            for (int i = 0; i < group.size(); i++) {
                String kw = Pattern.quote(group.get(i));
                regex.append(kw);
                if (i < group.size() - 1) {
                    regex.append(".{0,").append(maxGap).append("}");
                }
            }
            System.out.println("检测拼接:"+regex.toString());
            System.out.println("获取检测简体内容:"+textSimplified);
            System.out.println("获取检测繁体内容:"+textTraditional);
            Pattern pattern = Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            System.out.println("检测正则校验规则:"+pattern);
            if (pattern.matcher(textSimplified).find() || pattern.matcher(textTraditional).find()) {
                return true;
            }
        }
        return false;
    }

}
