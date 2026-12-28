package com.ecommerce.productservice.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Service to validate and upload product images to Cloudinary.
 * Images are streamed directly from memory to Cloudinary and never stored on the local disk.
 */
@Service
public class CloudinaryService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryService.class);

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    @Autowired
    private Cloudinary cloudinary;

    /**
     * Upload an image to Cloudinary and return the secure HTTPS URL.
     *
     * @param file MultipartFile from the request
     * @return secure_url string returned by Cloudinary
     */
    public String uploadImage(MultipartFile file) {
        validateFile(file);

        try {
            log.info("Uploading image [{}] ({} bytes) to Cloudinary...",
                    file.getOriginalFilename(), file.getSize());

            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "ecommerce-products",
                            "resource_type", "image"
                    )
            );

            String secureUrl = (String) uploadResult.get("secure_url");
            if (secureUrl == null || secureUrl.isBlank()) {
                throw new RuntimeException("Cloudinary upload failed: secure_url was not returned.");
            }

            log.info("Image uploaded successfully to Cloudinary: {}", secureUrl);
            return secureUrl;

        } catch (IOException e) {
            log.error("Failed to read image bytes: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to read image file data: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Cloudinary upload exception: {}", e.getMessage(), e);
            throw new RuntimeException("Image upload to Cloudinary failed: " + e.getMessage(), e);
        }
    }

    /**
     * Validates that the file is not null, not empty, and has an allowed MIME type.
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file cannot be null or empty.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_EXTENSIONS.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Unsupported file format: " + contentType + ". Only JPEG, PNG, WEBP, and GIF are allowed."
            );
        }
    }
}
