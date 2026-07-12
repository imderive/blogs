package com.blog.controller;

import com.aliyun.oss.OSS;
import com.blog.common.Result;
import com.blog.config.OssConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/api/admin")
public class UploadController {

    @Autowired
    private OSS ossClient;

    @Autowired
    private OssConfig ossConfig;

    @Operation(summary = "上传图片到OSS")
    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        String ext = originalName != null ? originalName.substring(originalName.lastIndexOf(".")) : ".png";
        String objectName = "blog/" + UUID.randomUUID().toString() + ext;

        ossClient.putObject(ossConfig.getBucketName(), objectName, file.getInputStream());

        String url = ossConfig.getDomain() + "/" + objectName;
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        return Result.success(result);
    }
}
