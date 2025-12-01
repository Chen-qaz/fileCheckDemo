package com.example.pocdemo.utils;

import org.apache.tika.Tika;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
/**
 *
 * @author Chen
 * 校验文件真实格式-子程序1使用Tika进行校验
 */
public class FileFormatValidator {

    private static final Tika tika = new Tika();

    /**
     * 获取文件的真实MIME类型
     */
    public static String getRealMimeType(File file) {
        try (InputStream stream = new FileInputStream(file)) {
            // 使用Tika检测真实的MIME类型
            String mimeType = tika.detect(stream);
//            System.out.println("文件: " + file.getName());
//            System.out.println("真实MIME类型: " + mimeType);
            return mimeType;
        } catch (Exception e) {
            throw new RuntimeException("检测文件类型失败", e);
        }
    }
    /**
     * 验证文件扩展名是否与真实格式匹配
     */
    public static boolean isExtensionValid(File file) {
        String realMimeType = getRealMimeType(file);
        String extension = getFileExtension(file).toLowerCase();

        // 常见的文件类型映射
        switch (extension) {
            case "txt":
                return realMimeType.equals("text/plain");
            case "pdf":
                return realMimeType.equals("application/pdf");
            case "jpg":
            case "jpeg":
                return realMimeType.equals("image/jpeg");
            case "png":
                return realMimeType.equals("image/png");
            case "doc":
                return realMimeType.equals("application/msword");
            case "docx":
                return realMimeType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            case "xls":
                return realMimeType.equals("application/vnd.ms-excel");
            case "xlsx":
                return realMimeType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            case "zip":
                return realMimeType.equals("application/zip");
            case "exe":
                return realMimeType.startsWith("application/") && realMimeType.contains("executable");
            default:
                return true; // 未知扩展名不进行验证
        }
    }

    /**
     * 检测文件是否被伪装（例如：txt扩展名的exe文件）
     */
    public static boolean isFileDisguised(File file) {
        String realMimeType = getRealMimeType(file);
        String extension = getFileExtension(file).toLowerCase();

        // 危险的文件类型伪装检测
        if (realMimeType.contains("executable") || realMimeType.contains("application/x-msdownload")) {
            return !extension.equals("exe") && !extension.equals("dll");
        }

        // 脚本文件伪装检测
        if (realMimeType.equals("text/x-python") || realMimeType.equals("application/x-javascript")) {
            return !extension.equals("py") && !extension.equals("js");
        }

        return false;
    }

    public static String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        return lastDot > 0 ? name.substring(lastDot + 1) : "";
    }
}