package com.example.pocdemo.utils;

import java.io.File;
/**
 *
 *文件安全等级判定工具类
 * @author Chen
 */
public class FilePolicyHandler {

    public enum RiskLevel {LOW, MEDIUM, HIGH}

    public static RiskLevel evaluate(String content) {
        if (KeywordDetector.detectKeywords(content, SensitiveConfig.keywordGroups, 5)) {
            return RiskLevel.HIGH;
        }
        if (RegexDetector.detectByRegex(content, SensitiveConfig.regexList, 1)) {
            return RiskLevel.HIGH;
        }
        return RiskLevel.LOW;
    }

    public static void handleFile(File file, RiskLevel level) {
        switch (level) {
            case HIGH:
                System.out.println("隔离文件: " + file.getName());
                break;
            case MEDIUM:
                System.out.println("记录告警: " + file.getName());
                break;
            default:
                System.out.println("允许上传: " + file.getName());
        }
    }
}
