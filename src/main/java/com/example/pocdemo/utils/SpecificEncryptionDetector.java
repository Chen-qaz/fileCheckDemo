package com.example.pocdemo.utils;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
/**
 *针对特定格式的检测器
 * @author Chen
 */
public class SpecificEncryptionDetector {

    /**
     * 检测ZIP文件是否加密
     */
    public static boolean isEncryptedZip(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             ZipInputStream zis = new ZipInputStream(fis)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getMethod() == ZipEntry.DEFLATED && entry.getCrc() == 0) {
                    // CRC为0可能表示加密条目
                    return true;
                }

                // 尝试读取少量数据，如果失败可能是加密的
                byte[] buffer = new byte[1024];
                try {
                    int read = zis.read(buffer);
                    if (read == -1) {
                        // 正常读取结束
                    }
                } catch (Exception e) {
                    // 读取异常可能表示加密
                    return true;
                }
            }
        } catch (IOException e) {
            // 文件损坏或加密
            return true;
        }
        return false;
    }

    /**
     * 检测PDF文件是否加密
     */
    public static boolean isEncryptedPdf(File file) {
        try {
            byte[] header = Files.readAllBytes(file.toPath());
            String content = new String(header, "ISO-8859-1");

            // 检查PDF加密标记
            return content.contains("/Encrypt") ||
                    content.contains("/Filter/Standard") ||
                    content.contains("/Encryption");
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 检测Office文档是否加密
     */
    public static boolean isEncryptedOfficeDocument(File file) {
        try {
            byte[] header = Files.readAllBytes(file.toPath());

            // Office文档的加密特征
            String headerStr = new String(header, "ISO-8859-1");
            return headerStr.contains("EncryptedPackage") ||
                    headerStr.contains("Encryption") ||
                    headerStr.contains("Password");
        } catch (IOException e) {
            return false;
        }
    }
}