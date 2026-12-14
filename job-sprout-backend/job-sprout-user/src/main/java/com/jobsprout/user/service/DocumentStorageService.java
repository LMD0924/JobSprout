package com.jobsprout.user.service;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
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
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 聊天文档存储：仅允许 doc/docx/pdf，校验真实文件头后再落盘，避免伪装扩展名上传。
 * 文件名由服务端生成，杜绝目录穿越。
 */
@Service
public class DocumentStorageService {
    private static final long MAX_SIZE = 5 * 1024 * 1024;
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "doc", "application/msword",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "pdf", "application/pdf");
    private static final byte[] OLE2_MAGIC = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};
    private final Path root;

    public DocumentStorageService(@Value("${storage.document-dir:./.uploads/docs}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
    }

    public record UploadedDocument(String url, String name, long size, String contentType, String ext) { }

    public UploadedDocument upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("请选择文件");
        if (file.getSize() > MAX_SIZE) throw new BusinessException("文件不能超过 5 MB");

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String name = Path.of(original.replace('\\', '/')).getFileName().toString();
        if (name.isBlank() || name.length() > 200) throw new BusinessException("文件名不合法");
        int dot = name.lastIndexOf('.');
        if (dot < 0) throw new BusinessException("仅支持 DOC、DOCX、PDF 文件");
        String ext = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!Set.of("doc", "docx", "pdf").contains(ext)) {
            throw new BusinessException("仅支持 DOC、DOCX、PDF 文件");
        }

        Path target = null;
        try (InputStream in = file.getInputStream()) {
            byte[] head = new byte[8];
            int read = in.read(head);
            if (read < 4) throw new BusinessException("文件内容为空或已损坏");
            verifySignature(ext, head, file);

            Files.createDirectories(root);
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            target = root.resolve(filename);
            try (InputStream source = file.getInputStream()) {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return new UploadedDocument("/api/user/files/docs/" + filename, name,
                    Files.size(target), CONTENT_TYPES.get(ext), ext);
        } catch (IOException ex) {
            if (target != null) {
                try { Files.deleteIfExists(target); } catch (IOException ignored) { }
            }
            throw new BusinessException("文件保存失败，请稍后重试");
        }
    }

    /** 校验文件真实签名，拒绝仅改扩展名的伪装文件。 */
    private void verifySignature(String ext, byte[] head, MultipartFile file) throws IOException {
        if ("pdf".equals(ext)) {
            if (head.length < 5 || head[0] != '%' || head[1] != 'P' || head[2] != 'D' || head[3] != 'F' || head[4] != '-') {
                throw new BusinessException("不是有效的 PDF 文件");
            }
            return;
        }
        if ("doc".equals(ext)) {
            for (int i = 0; i < OLE2_MAGIC.length; i++) {
                if (head.length <= i || head[i] != OLE2_MAGIC[i]) throw new BusinessException("不是有效的 DOC 文件");
            }
            return;
        }
        // docx 是 zip 包，检查 zip 签名及内部 word/document.xml。
        if (head[0] != 'P' || head[1] != 'K' || head[2] != 3 || head[3] != 4) {
            throw new BusinessException("不是有效的 DOCX 文件");
        }
        boolean hasDocument = false;
        try (ZipInputStream zip = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) { hasDocument = true; break; }
            }
        } catch (IOException ignored) { /* 下方统一抛出 */ }
        if (!hasDocument) throw new BusinessException("不是有效的 DOCX 文件");
    }

    public Resource read(String filename) {
        if (!filename.matches("[a-f0-9]{32}\\.(doc|docx|pdf)")) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        Path path = root.resolve(filename).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        return new FileSystemResource(path);
    }

    public String contentType(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        for (String ext : CONTENT_TYPES.keySet()) {
            if (lower.endsWith("." + ext)) return CONTENT_TYPES.get(ext);
        }
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}
