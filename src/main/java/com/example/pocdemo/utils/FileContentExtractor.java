package com.example.pocdemo.utils;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
/**
 * 读取文件内容，支持ocx,doc,xlsx,xls.txt文件
 * @author Chen
 *
 */
public class FileContentExtractor {

    private static final Tika tika = new Tika();

    private static final AutoDetectParser parser = new AutoDetectParser();

    /**
     *
     *读取docx,doc,xlsx,xls文件
     */
    public static String extractContent(File file) {
        try (InputStream stream = new FileInputStream(file)) {
            Metadata metadata = new Metadata();
            // 或者使用 TikaCoreProperties 中的常量
             metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, file.getName());
            // 使用 BodyContentHandler 来提取文本内容
            BodyContentHandler handler = new BodyContentHandler(-1); // -1 表示不限制大小
            ParseContext context = new ParseContext();
            context.set(Parser.class, parser);
            parser.parse(stream, handler, metadata, context);
            return handler.toString();
        } catch (IOException | TikaException | SAXException e) {
            throw new RuntimeException("解析文件失败: " + file.getAbsolutePath(), e);
        }
    }
    /**
     *
     *读取txt文件
     */
    public static String readTextFileWithEncodingDetection(File file) {
        // 常见的中文编码列表
            String encoding="UTF-8";
            try {
                byte[] fileBytes = Files.readAllBytes(file.toPath());
                String content = new String(fileBytes, encoding);
//                System.out.println("成功使用编码: " + encoding);
                return content;
            } catch (Exception e) {
                System.out.println("编码 " + encoding + " 失败: " + e.getMessage());
            }
        // 如果所有编码都失败，使用UTF-8作为默认
        try {
            return new String(Files.readAllBytes(file.toPath()), "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("读取文件失败", e);
        }
    }
}
