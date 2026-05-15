package com.ffat.eticaret.product.controller;

import com.ffat.eticaret.product.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageController {

  private final ImageService imageService;

  @PostMapping("/upload")
  public ResponseEntity<Map<String, String>> uploadImage(
      @RequestParam("file") MultipartFile file) {
    String imageUrl = imageService.uploadImage(file);
    return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
  }
}
