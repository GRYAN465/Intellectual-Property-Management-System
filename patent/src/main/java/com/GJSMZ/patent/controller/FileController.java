package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

@Slf4j
@Validated
@RestController
@RequestMapping("/api")
public class FileController {
    @PostMapping("/uploadFile")
    public Result<String> upload(@RequestParam MultipartFile file) {
        try {
            // 1. 构建目标目录路径
            String destDir = System.getProperty("user.dir") + File.separator + "uploads";
            File newFile = new File(destDir, file.getOriginalFilename());

            // 2. 确保目录存在
            File parentFile = newFile.getParentFile();
            if (!parentFile.exists()) {
                boolean created = parentFile.mkdirs();
                log.info("创建目录 {} : {}", parentFile.getAbsolutePath(), created ? "成功" : "失败");
                if (!created) {
                    return Result.error("无法创建目录");
                }
            }

            // 3. 保存文件
            file.transferTo(newFile);
            log.info("文件上传成功: {}", newFile.getAbsolutePath());

            // 4. 返回成功响应
            return Result.success("上传成功"+ newFile.getAbsolutePath());

        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("上传失败: " + e.getMessage());
        }
    }

}