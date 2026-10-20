package com.jobsprout.user.service;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** 本地图片存储：校验真实内容并重新编码，不使用用户提供的文件名作为磁盘路径。 */
@Service
public class ImageStorageService {
    private static final long MAX_SIZE = 5 * 1024 * 1024;
    private final Path root;

    public ImageStorageService(@Value("${storage.image-dir:./.uploads/images}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
    }

    public record UploadedImage(String url, String name, long size, String contentType) { }

    public UploadedImage upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("请选择图片");
        if (file.getSize() > MAX_SIZE) throw new BusinessException("图片不能超过 5 MB");
        Path target = null;
        try (InputStream source = file.getInputStream();
             ImageInputStream input = ImageIO.createImageInputStream(source)) {
            if (input == null) throw new BusinessException("无法读取图片");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new BusinessException("请上传有效的 JPG、PNG 或 GIF 图片");
            ImageReader reader = readers.next();
            BufferedImage image;
            String outputFormat;
            try {
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!Set.of("jpeg", "jpg", "png", "gif").contains(format)) {
                    throw new BusinessException("仅支持 JPG、PNG、GIF 图片");
                }
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > 20_000_000L) {
                    throw new BusinessException("图片像素不能超过 2000 万，请压缩后上传");
                }
                image = reader.read(0);
                outputFormat = format.equals("jpeg") || format.equals("jpg") ? "jpg" : "png";
            } finally {
                reader.dispose();
            }
            Files.createDirectories(root);
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + outputFormat;
            target = root.resolve(filename);
            // 去掉原始元数据及潜在附加内容；GIF 保存为首帧静态 PNG。
            if (!ImageIO.write(image, outputFormat, target.toFile())) throw new IOException("Image encoder unavailable");
            return new UploadedImage("/api/user/files/images/" + filename, file.getOriginalFilename(),
                    Files.size(target), outputFormat.equals("jpg") ? "image/jpeg" : "image/png");
        } catch (IOException ex) {
            if (target != null) {
                try { Files.deleteIfExists(target); } catch (IOException ignored) { }
            }
            throw new BusinessException("图片处理或保存失败，请稍后重试");
        }
    }

    public Resource read(String filename) {
        // 严格限定服务端生成的文件名，拒绝目录穿越和任意文件读取。
        if (!filename.matches("[a-f0-9]{32}\\.(jpg|png)")) {
            throw new BusinessException(ResultCode.NOT_FOUND, "图片不存在");
        }
        Path path = root.resolve(filename).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "图片不存在");
        }
        return new FileSystemResource(path);
    }
}
