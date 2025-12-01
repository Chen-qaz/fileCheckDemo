package com.example.pocdemo.utils;

import java.io.*;
import java.nio.file.Files;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
/**
 *加密文件判定工具类
 * @author Chen
 */
public class EncryptedFileDetector {

    // 常见加密文件扩展名
    private static final Set<String> ENCRYPTED_EXTENSIONS = new HashSet<>(Arrays.asList(
            // 压缩加密格式
            "zip", "rar", "7z", "gz", "tar", "cab",
            // 文档加密格式
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            // 证书和密钥格式
            "p12", "pfx", "pem", "key", "cer", "crt", "jks", "keystore",
            // 加密容器格式
            "pgp", "gpg", "asc", "enc", "crypt", "locked",
            // 其他加密格式
            "aes", "des", "rsa", "pkcs", "p7b", "p7c"
    ));

    // 常见加密文件魔数（文件头签名）
    private static final byte[][] ENCRYPTED_FILE_SIGNATURES = {
            // ZIP格式 (包括加密ZIP)
            {0x50, 0x4B, 0x03, 0x04},
            {0x50, 0x4B, 0x05, 0x06},
            {0x50, 0x4B, 0x07, 0x08},
            // RAR格式
            {0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x00},
            {0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x01, 0x00},
            // 7-Zip格式
            {0x37, 0x7A, (byte) 0xBC, (byte) 0xAF, 0x27, 0x1C},
            // PDF格式 (可能加密)
            {0x25, 0x50, 0x44, 0x46},
            // PGP/GPG格式
            {(byte) 0x99, 0x00},
            {(byte) 0x99, 0x01},
            // Windows加密文件
            {(byte) 0xFE, (byte) 0xEF, 0x00, 0x01}  // EFS加密文件
    };

    /**
     * 综合检测文件是否加密
     */
    public static EncryptionDetectionResult detectEncryptedFile(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return new EncryptionDetectionResult(false, "文件不存在或不是普通文件", 0.0);
        }

        try {
            double confidence = 0.0;
            StringBuilder evidence = new StringBuilder();

            // 1. 检查文件扩展名
            double extConfidence = checkFileExtension(file);
            if (extConfidence > 0) {
                confidence += extConfidence;
                evidence.append("文件扩展名特征; ");
            }

            // 2. 检查文件魔数
            double magicConfidence = checkFileMagicNumber(file);
            if (magicConfidence > 0) {
                confidence += magicConfidence;
                evidence.append("文件魔数特征; ");
            }

            // 3. 检查熵值（加密文件通常有高熵）
            double entropyConfidence = checkFileEntropy(file);
            if (entropyConfidence > 0) {
                confidence += entropyConfidence;
                evidence.append("高熵值特征; ");
            }

            // 4. 检查文件大小（某些加密格式有固定大小特征）
            double sizeConfidence = checkFileSize(file);
            if (sizeConfidence > 0) {
                confidence += sizeConfidence;
                evidence.append("文件大小特征; ");
            }

            // 5. 检查文件内容模式
            double patternConfidence = checkFilePatterns(file);
            if (patternConfidence > 0) {
                confidence += patternConfidence;
                evidence.append("内容模式特征; ");
            }

            boolean isEncrypted = confidence >= 0.6; // 置信度阈值

            return new EncryptionDetectionResult(isEncrypted, evidence.toString(), confidence);

        } catch (IOException e) {
            return new EncryptionDetectionResult(false, "文件读取失败: " + e.getMessage(), 0.0);
        }
    }

    /**
     * 检查文件扩展名
     */
    private static double checkFileExtension(File file) {
        String fileName = file.getName().toLowerCase();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            String extension = fileName.substring(dotIndex + 1);
            if (ENCRYPTED_EXTENSIONS.contains(extension)) {
                return 0.3; // 扩展名匹配，中等置信度
            }
        }
        return 0.0;
    }

    /**
     * 检查文件魔数（文件头签名）
     */
    private static double checkFileMagicNumber(File file) throws IOException {
        byte[] header = readFileHeader(file, 8); // 读取前8字节

        for (byte[] signature : ENCRYPTED_FILE_SIGNATURES) {
            if (startsWith(header, signature)) {
                return 0.4; // 魔数匹配，较高置信度
            }
        }
        return 0.0;
    }

    /**
     * 检查文件熵值（加密文件通常有高熵）
     */
    private static double checkFileEntropy(File file) throws IOException {
        byte[] data = Files.readAllBytes(file.toPath());
        if (data.length == 0) return 0.0;

        double entropy = calculateEntropy(data);

        // 熵值超过7.0通常表示加密或压缩数据
        if (entropy > 7.0) {
            return 0.3;
        } else if (entropy > 6.0) {
            return 0.1;
        }
        return 0.0;
    }

    /**
     * 计算字节数组的熵值
     */
    private static double calculateEntropy(byte[] data) {
        int[] frequency = new int[256];
        for (byte b : data) {
            frequency[b & 0xFF]++;
        }

        double entropy = 0.0;
        for (int count : frequency) {
            if (count > 0) {
                double probability = (double) count / data.length;
                entropy -= probability * (Math.log(probability) / Math.log(2));
            }
        }
        return entropy;
    }

    /**
     * 检查文件大小特征
     */
    private static double checkFileSize(File file) {
        long size = file.length();

        // 某些加密格式有特定的大小特征
        // 例如：某些加密容器的固定大小或特定倍数
        if (size % 16 == 0 || size % 512 == 0) {
            return 0.1; // 块大小特征，低置信度
        }

        // 非常小的文件可能是密钥文件
        if (size > 0 && size < 1024) {
            try {
                byte[] content = Files.readAllBytes(file.toPath());
                if (isLikelyKeyFile(content)) {
                    return 0.2;
                }
            } catch (IOException e) {
                // 忽略读取错误
            }
        }

        return 0.0;
    }

    /**
     * 检查文件内容模式
     */
    private static double checkFilePatterns(File file) throws IOException {
        byte[] data = Files.readAllBytes(file.toPath());

        // 检查是否有明显的加密特征
        if (containsEncryptedPatterns(data)) {
            return 0.2;
        }

        // 检查是否为Base64编码的加密数据
        if (isLikelyBase64Encoded(data)) {
            return 0.15;
        }

        return 0.0;
    }

    /**
     * 判断是否为密钥文件
     */
    private static boolean isLikelyKeyFile(byte[] data) {
        String content = new String(data).toLowerCase();
        return content.contains("-----begin") &&
                (content.contains("private key") || content.contains("public key"));
    }

    /**
     * 检查是否包含加密模式
     */
    private static boolean containsEncryptedPatterns(byte[] data) {
        // 加密数据通常没有明显的可读字符串
        int readableChars = 0;
        for (byte b : data) {
            if ((b >= 0x20 && b <= 0x7E) || b == 0x0A || b == 0x0D) {
                readableChars++;
            }
        }

        double readability = (double) readableChars / data.length;
        return readability < 0.3; // 可读字符比例很低
    }

    /**
     * 判断是否为Base64编码数据
     */
    private static boolean isLikelyBase64Encoded(byte[] data) {
        if (data.length < 4) return false;

        String content = new String(data);
        // Base64特征：只包含特定字符，长度是4的倍数
        return content.matches("^[a-zA-Z0-9+/]*={0,2}$") &&
                content.length() % 4 == 0;
    }

    /**
     * 读取文件头
     */
    private static byte[] readFileHeader(File file, int length) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[length];
            int bytesRead = fis.read(header);
            if (bytesRead < length) {
                return Arrays.copyOf(header, bytesRead);
            }
            return header;
        }
    }

    /**
     * 检查字节数组是否以指定前缀开始
     */
    private static boolean startsWith(byte[] array, byte[] prefix) {
        if (array.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (array[i] != prefix[i]) return false;
        }
        return true;
    }

    /**
     * 检测结果类
     */
    public static class EncryptionDetectionResult {
        private final boolean isEncrypted;
        private final String evidence;
        private final double confidence;

        public EncryptionDetectionResult(boolean isEncrypted, String evidence, double confidence) {
            this.isEncrypted = isEncrypted;
            this.evidence = evidence;
            this.confidence = confidence;
        }

        public boolean isEncrypted() { return isEncrypted; }
        public String getEvidence() { return evidence; }
        public double getConfidence() { return confidence; }

        @Override
        public String toString() {
            return String.format("是否为加密文件: %s",
                    isEncrypted);
        }
    }
}
