package com.decoration.controller;

import com.decoration.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) throws IOException {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        String originalName = file.getOriginalFilename();
        String suffix = "";
        if (originalName != null && originalName.lastIndexOf('.') >= 0) {
            suffix = originalName.substring(originalName.lastIndexOf('.'));
        }

        String dirPath = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "images";
        File dir = new File(dirPath);
        if (!dir.exists() && !dir.mkdirs()) {
            return Result.error("创建上传目录失败");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        File dest = new File(dir, fileName);
        file.transferTo(dest);

        Map<String, String> data = new HashMap<>();
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        data.put("url", baseUrl + "/uploads/images/" + fileName);
        return Result.success(data);
    }
}
