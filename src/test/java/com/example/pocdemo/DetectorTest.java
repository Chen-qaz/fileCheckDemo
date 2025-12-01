package com.example.pocdemo;

import com.example.pocdemo.utils.*;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

public class DetectorTest {

    /**
     *加密文件判定工具类-暂时将zip包认定为加密文件
     */
    @Test
    public void testFile(){
        // 测试文件
        File[] testFiles = {
//                new File("D:\\testwj\\1.txt"),
                new File("D:\\testwj\\加密文件.zip")

        };
        System.out.println("=== 文件加密检测 ===");
        for (File file : testFiles) {
            if (!file.exists()) {
                System.out.println("文件不存在: " + file.getName());
                continue;
            }
            System.out.println("\n检测文件: " + file.getName());
            System.out.println("文件大小: " + file.length() + " bytes");
            // 综合检测
            EncryptedFileDetector.EncryptionDetectionResult result =
                    EncryptedFileDetector.detectEncryptedFile(file);
            System.out.println(result.isEncrypted());//是否为加密文件
            System.out.println("综合检测结果: " + result);//最终返回校验结果
            // 特定格式检测
            if (file.getName().toLowerCase().endsWith(".zip")) {
                boolean zipEncrypted = SpecificEncryptionDetector.isEncryptedZip(file);
                System.out.println("ZIP加密检测: " + zipEncrypted);
            }

            if (file.getName().toLowerCase().endsWith(".pdf")) {
                boolean pdfEncrypted = SpecificEncryptionDetector.isEncryptedPdf(file);
                System.out.println("PDF加密检测: " + pdfEncrypted);
            }
        }
    }

    /**
     *返回是否匹配上关键词-方法1
     */
    @Test
    public void testKeywordDetection() {
//        String text = "用户身份证号码是 123456-19900101-1X";
        File file = new File("D:\\testwj\\1.txt");
        String text = FileContentExtractor.readTextFileWithEncodingDetection(file);//支持txt文件
        boolean result = KeywordDetector.detectKeywords(text, SensitiveConfig.keywordGroups, 5);
        System.out.println("关键词验证返回结果："+result);

    }

    /**
     *返回匹配上的关键词信息-方法2
     */
    @Test
    public void testKeyWordDeatail(){
//        File file = new File("D:\\testwj\\1.txt");
//        String text = FileContentExtractor.readTextFileWithEncodingDetection(file);//支持txt文件
        String text ="李四的手机号是13812345678，邮箱lisi@company.com，地址是广州市天河区体育西路";
        KeywordMatchInfo keywordMatchInfo = KeywordMatchInfo.detectKeywordsWithDetail(text, SensitiveConfig.keywordGroups, 5);
        System.out.println(keywordMatchInfo.getMatchedKeywords());
    }

    /**
     *正则表达式敏感信息检测-已完成
     */
    @Test
    public void testRegexDetection() {
//        String text = "银行卡号 6222-1234-5678-9012";
//        boolean b = RegexDetector.detectByRegex(text, SensitiveConfig.regexList, 1);
//        System.out.println("正则表达式检测:"+b);
        // 测试数据
        String[] testCases = {
//                "银行卡号6222123456789012,身份证号码411526199204033211"
        "这是一段普通文本银行卡号6222123456789012!","姓名陈鹏","李四的手机是13812345678，邮箱lisi@company.com，住在广州市天河区体育西路"
        };
        for (int i = 0; i < testCases.length; i++) {
            List<SensitiveDataDetector.SensitiveDataMatch> matches =
                    SensitiveDataDetector.detectSensitiveData(testCases[i]);

            if (matches.isEmpty()) {
                System.out.println("未检测到敏感信息");
            } else {
                System.out.println("警告！检测到敏感信息");
                for (SensitiveDataDetector.SensitiveDataMatch match : matches) {
                    String keyWord = match.getDataType();
                    String matchedText = match.getMatchedText();
                    System.out.println("keyWord:"+keyWord);
                    System.out.println("keyWordValue:"+matchedText);
                }
            }
        }
    }

    /**
     *读取文件内容，支持docx,doc,xlsx,xls.txt文件-已完成
     */
    @Test
    public void testFileEvaluation() throws Exception {
//        File file = new File("D:\\testwj\\1.txt");
//        File file = new File("D:\\testwj\\2.docx");
        File file = new File("D:\\testwj\\3.xlsx");
//        File file = new File("D:\\testwj\\4.doc");
//        File file = new File("D:\\testwj\\5.xls");
        String content = FileContentExtractor.extractContent(file);//支持docx,doc,xlsx,xls
//        String content = FileContentExtractor.readTextFileWithEncodingDetection(file);//支持txt文件
        FilePolicyHandler.RiskLevel level = FilePolicyHandler.evaluate(content);
        System.out.println("成功读取内容为: " + content);
        System.out.println("文件内容安全等级: " + level);
    }

    /**
     *验证文件真实性，防篡改-已完成
     */
    @Test
    public void testFileValidation() {
        File testFile = new File("D:\\testwj\\3.xlsx");
        // 文件真实性验证
        FileSecurityValidator.FileValidationResult result =
                FileSecurityValidator.validateFile(testFile);
        System.out.println(result.getExtensionValid());//真实性
        System.out.println(result.getDisguised());//是否被伪装
        System.out.println(result.getFileType());//文件真实格式
    }
}
