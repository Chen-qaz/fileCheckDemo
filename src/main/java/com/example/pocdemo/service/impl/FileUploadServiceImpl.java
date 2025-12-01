package com.example.pocdemo.service.impl;

import com.example.pocdemo.result.FileUploadResult;
import com.example.pocdemo.service.FileUploadService;
import com.example.pocdemo.utils.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    /**
     * 上传文件路径
     */
    @Value("${file.upload.dir}")
    private String uploadDir;

    /**
     * 允许上传的文件格式
     */
    @Value("${file.upload.allowed-extensions}")
    private String allowedExtensions;

    /**
     * 上传单个文件
     */
    @Override
    public FileUploadResult uploadFile(MultipartFile file) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 检查文件扩展名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        if (!isAllowedExtension(fileExtension)) {
            throw new IllegalArgumentException("不支持的文件类型: " + fileExtension);
        }
        try {
            //对文件开始做检测识别
            String checkMessage = checkFile(file);
            if(StringUtils.isNotBlank(checkMessage)){
                System.out.println("文件检测不通过："+checkMessage);
            }

            // 创建上传目录
            createUploadDirectory();

            // 生成新的文件名（避免重名）
            String newFileName = generateNewFileName(originalFileName, fileExtension);

            // 创建日期目录
            String dateDir = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String fullDirPath = uploadDir + File.separator + dateDir;
            Path datePath = Paths.get(fullDirPath);
            if (!Files.exists(datePath)) {
                Files.createDirectories(datePath);
            }

            // 保存文件
            Path filePath = datePath.resolve(newFileName);

                file.transferTo(filePath.toFile());

            // 返回上传结果
            return new FileUploadResult(
                    originalFileName,
                    filePath.toString(),
                    file.getSize(),
                    file.getContentType(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 文件检测项
     */

    private String checkFile(MultipartFile file) {
        String message = null;
        try {
            File checkFile = new File(file.getOriginalFilename());
            file.transferTo(checkFile);

            if(!checkFile.exists()){
                message = "文件不存在!";
            }
            //1.文件真实性检测
            FileSecurityValidator.FileValidationResult result = FileSecurityValidator.validateFile(checkFile);
            System.out.println(result.getExtensionValid());//真实性
            System.out.println(result.getDisguised());//是否被伪装
            System.out.println(result.getFileType());//文件真实格式
            if(!result.getExtensionValid()){
                message = "真实性错误!";
            }
            if(!result.getDisguised()){
                message = "文件被篡改!";
            }
            //2.读取文件内容
            String content = "";
            if(StringUtils.equals(result.getFileType(),"txt")){
              content = FileContentExtractor.readTextFileWithEncodingDetection(checkFile);//支持txt文件
            } else{
              content = FileContentExtractor.extractContent(checkFile);//支持docx,doc,xlsx,xls
            }
            if(StringUtils.isBlank(content)){
                message = "文件读取内容失败，请确认文件格式是否在支持范围内！";
            }
            String cleanContent = content.replaceAll("\\s+", " ");
            cleanContent= cleanContent.trim();
            //3.关键词匹配
            boolean keywordFlag = KeywordDetector.detectKeywords(cleanContent, SensitiveConfig.keywordGroups, 5);
            if(keywordFlag){
                message = "此文件存在敏感关键词";
            }
            //4.敏感词正则表达式检测
             List<SensitiveDataDetector.SensitiveDataMatch> matches =
                        SensitiveDataDetector.detectSensitiveData(cleanContent);
            if (!matches.isEmpty()) {
                message = "敏感关键词正则检测到文件中存在敏感词!";
            }
            //5.测试文件是否处于加密文件
            boolean encryptedFlag = true;
            EncryptedFileDetector.EncryptionDetectionResult encryptedFile =
                    EncryptedFileDetector.detectEncryptedFile(checkFile);
            System.out.println(encryptedFile.isEncrypted());//是否为加密文件
            System.out.println("综合检测结果: " + encryptedFile);//最终返回校验结果
            encryptedFlag = encryptedFile.isEncrypted();
                // 特定格式检测
            if (file.getName().toLowerCase().endsWith(".zip")) {
                boolean zipEncrypted = SpecificEncryptionDetector.isEncryptedZip(checkFile);
                encryptedFlag = zipEncrypted;
                System.out.println("ZIP加密检测: " + zipEncrypted);
            }

            if (file.getName().toLowerCase().endsWith(".pdf")) {
                boolean pdfEncrypted = SpecificEncryptionDetector.isEncryptedPdf(checkFile);
                encryptedFlag = pdfEncrypted;
                System.out.println("PDF加密检测: " + pdfEncrypted);
            }
            if(!encryptedFlag){
                message = "上传文件为加密文件，请谨慎上传！";
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return message;

    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 检查文件扩展名是否允许
     */
    private boolean isAllowedExtension(String extension) {
        String[] extensions = allowedExtensions.split(",");
        for (String ext : extensions) {
            if (ext.trim().equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 生成新的文件名
     */
    private String generateNewFileName(String originalFileName, String extension) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + "." + extension;
    }

    /**
     * 创建上传目录
     */
    private void createUploadDirectory() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }
}
