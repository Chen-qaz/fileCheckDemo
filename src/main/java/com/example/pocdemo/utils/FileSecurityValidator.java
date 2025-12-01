package com.example.pocdemo.utils;

import java.io.File;

/**
 *
 * 校验文件真实格式-主程序
 * @author Chen
 */
public class FileSecurityValidator{

    /**
     * 综合文件安全检查
     */
    public static FileValidationResult validateFile(File file) {
        FileValidationResult result = new FileValidationResult();
        result.setFileName(file.getName());
        result.setFileSize(file.length());

        try {
            // 使用Tika检测
            String tikaMimeType = FileFormatValidator.getRealMimeType(file);
            result.setTikaMimeType(tikaMimeType);

            // 使用魔数检测
            String magicMimeType = MagicNumberValidator.detectByMagicNumber(file);
            result.setMagicMimeType(magicMimeType);

            // 检查扩展名是否匹配
            boolean extensionValid = FileFormatValidator.isExtensionValid(file);
            if(extensionValid){
                String extension = FileFormatValidator.getFileExtension(file);
                result.setFileType(extension);
            }
            result.setExtensionValid(extensionValid);

            // 检查是否被伪装
            boolean isDisguised = FileFormatValidator.isFileDisguised(file);
            result.setDisguised(isDisguised);

            // 综合风险评估
            if (isDisguised || !extensionValid) {
                result.setRiskLevel("HIGH");
            } else if (tikaMimeType.contains("executable") || tikaMimeType.contains("script")) {
                result.setRiskLevel("MEDIUM");
            } else {
                result.setRiskLevel("LOW");
            }

        } catch (Exception e) {
            result.setRiskLevel("UNKNOWN");
            result.setErrorMessage(e.getMessage());
        }

        return result;
    }

    public static class FileValidationResult {
        private String fileName;
        private long fileSize;
        private String tikaMimeType;
        private String magicMimeType;
        private boolean extensionValid;
        private boolean disguised;
        private String riskLevel;
        private String errorMessage;
        private String fileType;

        // getters and setters
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public String getTikaMimeType() { return tikaMimeType; }
        public void setTikaMimeType(String tikaMimeType) { this.tikaMimeType = tikaMimeType; }
        public String getMagicMimeType() { return magicMimeType; }
        public void setMagicMimeType(String magicMimeType) { this.magicMimeType = magicMimeType; }
        public boolean isExtensionValid() { return extensionValid; }
        public void setExtensionValid(boolean extensionValid) { this.extensionValid = extensionValid; }
        public boolean getExtensionValid() { return extensionValid; }
        public boolean isDisguised() { return disguised; }
        public void setDisguised(boolean disguised) { this.disguised = disguised; }
        public boolean getDisguised() { return disguised; }
        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public String getFileType() {
            return fileType;
        }

        public void setFileType(String fileType) {
            this.fileType = fileType;
        }
    }
}
