package com.ffat.eticaret.product.service;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class ImageService {

  private final Cloudinary cloudinary;

  public String uploadImage(MultipartFile file) {
    if (file.isEmpty()) {
      throw new RuntimeException("Fayl boşdur");
    }

    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
      throw new RuntimeException("Yalnız şəkil faylı yükləyə bilərsiniz");
    }

    try {
      Map<String, Object> options = new HashMap<>();
      options.put("folder", "eticaret/products");
      options.put("resource_type", "image");

      Map uploadResult = cloudinary.uploader().upload(file.getBytes(), options);
      return uploadResult.get("secure_url").toString();

    } catch (Exception e) {
      log.error("Cloudinary xətası: ", e);
      throw new RuntimeException("Şəkil yüklənərkən xəta baş verdi: " + e.getMessage());
    }
  }

  public void deleteImage(String imageUrl) {
    try {
      String publicId = extractPublicId(imageUrl);
      cloudinary.uploader().destroy(publicId, new HashMap<>());
    } catch (IOException e) {
      throw new RuntimeException("Şəkil silinərkən xəta baş verdi");
    }
  }

  private String extractPublicId(String imageUrl) {

    String[] parts = imageUrl.split("/upload/");
    String afterUpload = parts[1];
    String withoutVersion = afterUpload.replaceFirst("v\\d+/", "");
    return withoutVersion.substring(0, withoutVersion.lastIndexOf("."));
    }

}
