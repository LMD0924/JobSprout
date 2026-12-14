package com.jobsprout.user.service;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** 聊天语音消息存储：webm/mp3/ogg/wav，5MB 上限，服务端生成文件名。 */
@Service
public class AudioStorageService {
    private static final long MAX_SIZE = 5 * 1024 * 1024;
    private static final Map<String, String> TYPES = Map.of(
            "webm", "audio/webm",
            "mp3", "audio/mpeg",
            "ogg", "audio/ogg",
            "wav", "audio/wav",
            "m4a", "audio/mp4");
    private final Path root;

    public AudioStorageService(@Value("${storage.audio-dir:./.uploads/audio}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
    }

    public record UploadedAudio(String url, String name, long size, String contentType, String ext, int duration) { }

    public UploadedAudio upload(MultipartFile file, Integer duration) {
        if (file == null || file.isEmpty()) throw new BusinessException("请选择语音文件");
        if (file.getSize() > MAX_SIZE) throw new BusinessException("语音不能超过 5 MB");
        String original = file.getOriginalFilename() == null ? "voice.webm" : file.getOriginalFilename();
        String name = Path.of(original.replace('\\', '/')).getFileName().toString();
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "webm" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!Set.of("webm", "mp3", "ogg", "wav", "m4a").contains(ext)) {
            throw new BusinessException("不支持的语音格式");
        }
        Path target = null;
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(root);
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            target = root.resolve(filename);
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            return new UploadedAudio("/api/user/files/audio/" + filename, name,
                    Files.size(target), TYPES.get(ext), ext, duration == null ? 0 : Math.max(0, Math.min(duration, 3600)));
        } catch (IOException ex) {
            if (target != null) { try { Files.deleteIfExists(target); } catch (IOException ignored) { } }
            throw new BusinessException("语音保存失败，请稍后重试");
        }
    }

    public Resource read(String filename) {
        if (!filename.matches("[a-f0-9]{32}\\.(webm|mp3|ogg|wav|m4a)")) {
            throw new BusinessException(ResultCode.NOT_FOUND, "语音不存在");
        }
        Path path = root.resolve(filename).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "语音不存在");
        }
        return new FileSystemResource(path);
    }

    public String contentType(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        for (String ext : TYPES.keySet()) if (lower.endsWith("." + ext)) return TYPES.get(ext);
        return "application/octet-stream";
    }
}
