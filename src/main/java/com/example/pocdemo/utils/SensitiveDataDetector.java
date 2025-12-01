package com.example.pocdemo.utils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *正则表达式检测敏感信息
 * @author Chen
 */
public class SensitiveDataDetector {

    // 放宽边界限制的正则表达式
    public static final List<String> REGEX_PATTERNS = Arrays.asList(
            // 身份证号 - 放宽边界，允许在中文文本中匹配
            "[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]",
            "[1-9]\\d{14}",

            // 手机号 - 11位数字
            "1[3-9]\\d{9}",

            // 银行卡号 - 13-19位数字
            "\\d{13,19}",

            // 机构代码证
            "[0-9A-HJ-NPQRTUWXY]{8}[-\\s]?[0-9X]",

            // 邮箱
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}",

            //姓名
            "\\b[\\u4e00-\\u9fa5]{2,4}\\b|\\b[A-Z][a-z]+(?:\\s+[A-Z][a-z]+)*\\b",

            //地址
            "\\b(?:[\\u4e00-\\u9fa5]+[省市县区街道路巷号栋单元室楼层]\\s*[-~]?\\s*)+[\\u4e00-\\u9fa5]*\\d*\\b"
    );

    private static final List<Pattern> COMPILED_PATTERNS;
    private static final List<String> DATA_TYPES = Arrays.asList(
            "身份证号", "身份证号", "手机号", "银行卡号", "机构代码证", "邮箱","姓名","地址"
    );

    static {
        COMPILED_PATTERNS = new ArrayList<>();
        for (String regex : REGEX_PATTERNS) {
            COMPILED_PATTERNS.add(Pattern.compile(regex));
        }
    }

    /**
     * 检测敏感信息（修复边界问题）
     */
    public static List<SensitiveDataMatch> detectSensitiveData(String text) {
        List<SensitiveDataMatch> matches = new ArrayList<>();

        if (text == null || text.trim().isEmpty()) {
            return matches;
        }

        for (int i = 0; i < COMPILED_PATTERNS.size(); i++) {
            Pattern pattern = COMPILED_PATTERNS.get(i);
            String regex = REGEX_PATTERNS.get(i);
            String dataType = DATA_TYPES.get(i);

            Matcher matcher = pattern.matcher(text);

            boolean found = false;
            while (matcher.find()) {
                found = true;
                String matchedText = matcher.group();

                // 验证匹配的文本是否真的是敏感数据（避免部分匹配）
                if (isValidMatch(dataType, matchedText, text, matcher.start(), matcher.end())) {
                    matches.add(new SensitiveDataMatch(dataType, matchedText, matcher.start(), matcher.end()));
//                    System.out.println("✓ " + dataType + ": '" + matchedText + "' 位置: " + matcher.start());
                }
            }

            if (!found) {
//                System.out.println("✗ " + dataType + ": 未匹配");
//                System.out.println("未匹配");
            }
        }

        // 去重处理
        return removeDuplicateMatches(matches);
    }

    /**
     * 验证匹配是否有效（避免部分匹配）
     */
    private static boolean isValidMatch(String dataType, String matchedText, String fullText, int start, int end) {
        // 检查前后字符，确保不是更长数字的一部分
        if (isNumericDataType(dataType)) {
            // 检查前一个字符
            if (start > 0) {
                char prevChar = fullText.charAt(start - 1);
                if (Character.isDigit(prevChar)) {
                    return false; // 前面是数字，说明是更长数字的一部分
                }
            }

            // 检查后一个字符
            if (end < fullText.length()) {
                char nextChar = fullText.charAt(end);
                if (Character.isDigit(nextChar)) {
                    return false; // 后面是数字，说明是更长数字的一部分
                }
            }
        }

        return true;
    }

    /**
     * 判断数据类型是否为数字类型
     */
    private static boolean isNumericDataType(String dataType) {
        return "身份证号".equals(dataType) || "手机号".equals(dataType) || "银行卡号".equals(dataType);
    }

    /**
     * 去除重复匹配
     */
    private static List<SensitiveDataMatch> removeDuplicateMatches(List<SensitiveDataMatch> matches) {
        List<SensitiveDataMatch> result = new ArrayList<>();
        Set<String> seenPositions = new HashSet<>();

        // 按匹配长度排序，优先保留更长的匹配（更具体）
        matches.sort((a, b) -> Integer.compare(b.getMatchedText().length(), a.getMatchedText().length()));

        for (SensitiveDataMatch match : matches) {
            String positionKey = match.getStart() + "-" + match.getEnd();
            if (!seenPositions.contains(positionKey)) {
                // 检查这个匹配是否完全包含在其他匹配中
                boolean isContained = false;
                for (SensitiveDataMatch existing : result) {
                    if (match.getStart() >= existing.getStart() && match.getEnd() <= existing.getEnd()) {
                        isContained = true;
                        break;
                    }
                }

                if (!isContained) {
                    seenPositions.add(positionKey);
                    result.add(match);
                }
            }
        }

        // 按位置重新排序
        result.sort((a, b) -> Integer.compare(a.getStart(), b.getStart()));
        return result;
    }

    /**
     * 简化的检测方法
     */
    public static boolean containsSensitiveData(String text) {
        return !detectSensitiveData(text).isEmpty();
    }

    public static class SensitiveDataMatch {
        private final String dataType;
        private final String matchedText;
        private final int start;
        private final int end;

        public SensitiveDataMatch(String dataType, String matchedText, int start, int end) {
            this.dataType = dataType;
            this.matchedText = matchedText;
            this.start = start;
            this.end = end;
        }

        public String getDataType() { return dataType; }
        public String getMatchedText() { return matchedText; }
        public int getStart() { return start; }
        public int getEnd() { return end; }

        @Override
        public String toString() {
            return String.format("类型: %s, 内容: %s", dataType, matchedText);
        }
    }
}