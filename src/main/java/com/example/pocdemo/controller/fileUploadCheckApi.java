package com.example.pocdemo.controller;

import com.example.pocdemo.response.ApiResponse;
import com.example.pocdemo.result.FileUploadResult;
import com.example.pocdemo.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/fileUploadCheckApi")
public class fileUploadCheckApi {

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 上传单个文件
     */
    @PostMapping("/upload")
    public ApiResponse<FileUploadResult> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            FileUploadResult result = fileUploadService.uploadFile(file);
            return ApiResponse.success("文件上传成功", result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("系统错误: " + e.getMessage());
        }
    }
}
