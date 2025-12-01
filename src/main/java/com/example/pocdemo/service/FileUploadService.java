package com.example.pocdemo.service;

import com.example.pocdemo.result.FileUploadResult;
import org.springframework.web.multipart.MultipartFile;

/***
 *
 *
 *文件上传实现service
 */

public interface FileUploadService {


    FileUploadResult uploadFile(MultipartFile file);
}
