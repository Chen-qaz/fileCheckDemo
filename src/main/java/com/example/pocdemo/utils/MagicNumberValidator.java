package com.example.pocdemo.utils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author Chen
 * 校验文件真实格式-子程序2使用魔法数进行校验
 */
public class MagicNumberValidator {

    // 常见文件类型的魔数字典
    private static final Map<String, String> MAGIC_NUMBERS = new HashMap<>();

    static {
        // 图片格式
        MAGIC_NUMBERS.put("FFD8FF", "image/jpeg"); // JPEG
        MAGIC_NUMBERS.put("89504E47", "image/png"); // PNG
        MAGIC_NUMBERS.put("47494638", "image/gif"); // GIF
        MAGIC_NUMBERS.put("424D", "image/bmp"); // BMP
        MAGIC_NUMBERS.put("52494646", "image/webp"); // WEBP

        // 文档格式
        MAGIC_NUMBERS.put("25504446", "application/pdf"); // PDF
        MAGIC_NUMBERS.put("D0CF11E0", "application/msword"); // DOC, XLS, PPT
        MAGIC_NUMBERS.put("504B0304", "application/zip"); // ZIP, DOCX, XLSX
        MAGIC_NUMBERS.put("504B0506", "application/zip"); // ZIP空文件
        MAGIC_NUMBERS.put("504B0708", "application/zip"); // ZIP spanned

        // 可执行文件
        MAGIC_NUMBERS.put("4D5A", "application/x-msdownload"); // EXE, DLL

        // 音频视频
        MAGIC_NUMBERS.put("494433", "audio/mpeg"); // MP3
        MAGIC_NUMBERS.put("000001BA", "video/mpeg"); // MPEG
        MAGIC_NUMBERS.put("000001B3", "video/mpeg"); // MPEG
        MAGIC_NUMBERS.put("66747970", "video/mp4"); // MP4

        // 文本文件 (文本文件没有固定的魔数，但可以检测BOM)
        MAGIC_NUMBERS.put("EFBBBF", "text/plain; charset=utf-8"); // UTF-8 BOM
        MAGIC_NUMBERS.put("FEFF", "text/plain; charset=utf-16be"); // UTF-16 BE BOM
        MAGIC_NUMBERS.put("FFFE", "text/plain; charset=utf-16le"); // UTF-16 LE BOM
    }

    /**
     * 通过魔数检测文件真实类型
     */
    public static String detectByMagicNumber(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[8]; // 读取前8个字节
            int bytesRead = fis.read(header);

            if (bytesRead < 4) {
                return "unknown/unknown";
            }

            // 将字节转换为十六进制字符串
            StringBuilder hexBuilder = new StringBuilder();
            for (int i = 0; i < Math.min(8, bytesRead); i++) {
                hexBuilder.append(String.format("%02X", header[i]));
            }
            String hexHeader = hexBuilder.toString();

//            System.out.println("文件头(十六进制): " + hexHeader);

            // 匹配魔数
            for (Map.Entry<String, String> entry : MAGIC_NUMBERS.entrySet()) {
                if (hexHeader.startsWith(entry.getKey())) {
//                    System.out.println("魔数匹配: " + entry.getKey() + " -> " + entry.getValue());
                    return entry.getValue();
                }
            }

            // 如果没有匹配的魔数，尝试检测是否为文本文件
            if (isLikelyTextFile(header)) {
                return "text/plain";
            }

            return "application/octet-stream"; // 未知二进制文件

        } catch (IOException e) {
            throw new RuntimeException("读取文件失败", e);
        }
    }

    /**
     * 检测文件是否为文本文件
     */
    private static boolean isLikelyTextFile(byte[] header) {
        for (byte b : header) {
            // 文本文件通常只包含可打印ASCII字符(0x20-0x7E)或控制字符(0x00-0x1F, 0x7F)
            if (b < 0x09 || (b > 0x0D && b < 0x20) && b != 0x1B && b != 0x1C && b != 0x1D && b != 0x1E && b != 0x1F) {
                return false;
            }
        }
        return true;
    }

    /**
     * 比较文件扩展名和真实格式
     */
    public static void validateFileFormat(File file) {
        String magicType = detectByMagicNumber(file);
        String extension = getFileExtension(file).toLowerCase();
/*

        System.out.println("=== 文件格式验证 ===");
        System.out.println("文件名: " + file.getName());
        System.out.println("文件扩展名: " + extension);
        System.out.println("魔数检测类型: " + magicType);
        System.out.println("扩展名是否匹配: " + isFormatMatch(extension, magicType));
*/

        if (!isFormatMatch(extension, magicType)) {
            System.out.println("⚠️  警告: 文件可能被伪装!");
        }
    }

    private static boolean isFormatMatch(String extension, String mimeType) {
        switch (extension) {
            case "jpg": case "jpeg": return mimeType.equals("image/jpeg");
            case "png": return mimeType.equals("image/png");
            case "gif": return mimeType.equals("image/gif");
            case "pdf": return mimeType.equals("application/pdf");
            case "doc": case "docx": return mimeType.contains("word") || mimeType.equals("application/zip");
            case "xls": case "xlsx": return mimeType.contains("excel") || mimeType.equals("application/zip");
            case "zip": return mimeType.equals("application/zip");
            case "exe": return mimeType.contains("executable") || mimeType.contains("msdownload");
            case "txt": return mimeType.equals("text/plain");
            default: return true;
        }
    }

    private static String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        return lastDot > 0 ? name.substring(lastDot + 1) : "";
    }
}