package com.example.pocdemo.utils;

import java.util.Arrays;
import java.util.List;
/**
 * 关键词组合配置-关键词识别配置类
 *
 */
public class SensitiveConfig {
    // 关键字组合示例（可配置）
    public static List<List<String>> keywordGroups = Arrays.asList(
            Arrays.asList("身份证", "号码"),
            Arrays.asList("银行卡"),
            Arrays.asList("机构代码证"),
            Arrays.asList("姓名"),
            Arrays.asList("地址"),
            Arrays.asList("卡号"),
            Arrays.asList("手机号"),
            Arrays.asList("手机"),
            Arrays.asList("邮箱")
    );

    // 正则表达式示例（带常见分隔符和变体）
    public static List<String> regexList = Arrays.asList(
            // 身份证 15/18位, 允许空格、横线分隔
            "\\b\\d{6}[-\\s]?\\d{8}[-\\s]?[\\dXx]\\b",
            "\\b\\d{15}\\b",
            "\\b\\d{18}\\b",

            // 手机号
            "\\b1[3-9]\\d{1}[-\\s]?\\d{4}[-\\s]?\\d{4}\\b",

            // 银行卡（13-19位数字）
            "\\b\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{1,7}\\b",

            // 机构代码证（8位-1位校验）
            "\\b\\d{8}-[\\dXx]\\b",

            // 护照：新增护照检测
            "\\b[EG][\\d]{7,8}\\b|\\b[A-Z]{1,2}\\d{6,9}\\b",

            // 邮箱：常见邮箱格式
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b"
    );

}
