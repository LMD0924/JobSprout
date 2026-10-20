package com.jobsprout.user.service;

import com.jobsprout.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ImageStorageServiceTest {
    @TempDir Path directory;

    @Test
    void uploadedImageCanBeReadAfterServiceRestart() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(16, 12, BufferedImage.TYPE_INT_RGB), "png", bytes);
        ImageStorageService service = new ImageStorageService(directory.toString());
        var result = service.upload(new MockMultipartFile("file", "../../avatar.png", "image/png", bytes.toByteArray()));
        assertTrue(result.url().matches("/api/user/files/images/[a-f0-9]{32}\\.png"));
        String name = result.url().substring(result.url().lastIndexOf('/') + 1);
        var resource = new ImageStorageService(directory.toString()).read(name);
        try (var input = resource.getInputStream()) {
            assertEquals(16, ImageIO.read(input).getWidth());
        }
        assertTrue(result.size() > 0);
    }

    @Test
    void rejectsFakeImageEvenWithImageExtensionAndMimeType() {
        var service = new ImageStorageService(directory.toString());
        assertThrows(BusinessException.class, () -> service.upload(
                new MockMultipartFile("file", "fake.png", "image/png", "<script>alert(1)</script>".getBytes())));
    }

    @Test
    void rejectsOversizedAndEmptyFilesAndPathTraversal() {
        var service = new ImageStorageService(directory.toString());
        assertThrows(BusinessException.class, () -> service.upload(
                new MockMultipartFile("file", "big.png", "image/png", new byte[5 * 1024 * 1024 + 1])));
        assertThrows(BusinessException.class, () -> service.upload(
                new MockMultipartFile("file", new byte[0])));
        assertThrows(BusinessException.class, () -> service.read("../pom.xml"));
        assertThrows(BusinessException.class, () -> service.read("0".repeat(32) + ".png"));
    }
}
