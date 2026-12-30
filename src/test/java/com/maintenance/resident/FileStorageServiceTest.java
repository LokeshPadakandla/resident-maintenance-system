
package com.maintenance.resident;

import com.maintenance.resident.service.FileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    // Test 1: Successfully save image
    @Test
    void testSaveFileSuccessfully() throws IOException {

        FileStorageService fileStorageService =
                new FileStorageService();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "photo.png",
                "image/png",
                "test image content".getBytes()
        );

        String fileName = fileStorageService.saveFile(file);

        assertNotNull(fileName);
        assertTrue(fileName.endsWith(".png"));
    }

    // Test 2: Empty file
    @Test
    void testSaveEmptyFile() {

        FileStorageService fileStorageService =
                new FileStorageService();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "photo.png",
                "image/png",
                new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> fileStorageService.saveFile(file)
        );
    }

    // Test 3: Invalid file type
    @Test
    void testSaveInvalidFileType() {

        FileStorageService fileStorageService =
                new FileStorageService();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> fileStorageService.saveFile(file)
        );
    }

    // Test 4: Null file
    @Test
    void testSaveNullFile() {

        FileStorageService fileStorageService =
                new FileStorageService();

        assertThrows(
                IllegalArgumentException.class,
                () -> fileStorageService.saveFile(null)
        );
    }
}
