package com.example.SecondStore.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
public class Util {
    private static String imagePath = "./uploads";

    @Value("${app.upload-dir:./uploads}")
    public void setImagePath(String uploadDir) {
        imagePath = uploadDir;
    }

    public static String SaveImage(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        assert originalFilename != null;
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID() + suffix;
        File directory = new File(imagePath);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create upload directory: " + imagePath);
        }
        File uploadFile = new File(directory, fileName);
        file.transferTo(uploadFile);
        return "/img/" + fileName;
    }
}
