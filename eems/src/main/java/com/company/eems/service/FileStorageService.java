package com.company.eems.service;

import com.company.eems.config.FileStorageProperties;
import com.company.eems.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;
    private final Path expenseProofLocation;
    private final Path paymentProofLocation;

    @Autowired
    public FileStorageService(FileStorageProperties fileStorageProperties) {
        this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir())
                .toAbsolutePath().normalize();

        this.expenseProofLocation = this.fileStorageLocation.resolve("expense-proofs");
        this.paymentProofLocation = this.fileStorageLocation.resolve("payment-proofs");

        try {
            Files.createDirectories(this.expenseProofLocation);
            Files.createDirectories(this.paymentProofLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create file storage directories.", ex);
        }
    }

    public String storeExpenseProof(MultipartFile file) {
        return storeFile(file, expenseProofLocation);
    }

    public String storePaymentProof(MultipartFile file) {
        return storeFile(file, paymentProofLocation);
    }

    private String storeFile(MultipartFile file, Path targetLocation) {
        // Validate file
        if (file.isEmpty()) {
            throw new BadRequestException("Cannot store empty file");
        }

        // Get original filename
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());

        // Validate filename
        if (originalFilename.contains("..")) {
            throw new BadRequestException("Filename contains invalid path sequence: " + originalFilename);
        }

        // Generate unique filename
        String fileExtension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0) {
            fileExtension = originalFilename.substring(dotIndex);
        }
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

        try {
            // Store file
            Path targetPath = targetLocation.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return uniqueFilename;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + originalFilename + ". Please try again!", ex);
        }
    }

    public Resource loadExpenseProof(String fileName) {
        return loadFile(fileName, expenseProofLocation);
    }

    public Resource loadPaymentProof(String fileName) {
        return loadFile(fileName, paymentProofLocation);
    }

    private Resource loadFile(String fileName, Path location) {
        try {
            Path filePath = location.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found: " + fileName, ex);
        }
    }

    public void deleteExpenseProof(String fileName) {
        deleteFile(fileName, expenseProofLocation);
    }

    public void deletePaymentProof(String fileName) {
        deleteFile(fileName, paymentProofLocation);
    }

    private void deleteFile(String fileName, Path location) {
        try {
            Path filePath = location.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("Could not delete file: " + fileName, ex);
        }
    }
}