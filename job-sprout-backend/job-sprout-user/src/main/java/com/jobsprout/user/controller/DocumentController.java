package com.jobsprout.user.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.user.service.DocumentStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 聊天文档（DOC / DOCX / PDF）上传与下载。 */
@RestController
@RequestMapping("/api/user/files/docs")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentStorageService storage;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<DocumentStorageService.UploadedDocument> upload(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestPart("file") MultipartFile file) {
        if (userId == null || userId <= 0) throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        return Result.success(storage.upload(file));
    }

    /** 下载需登录（网关统一鉴权），文件名经过清洗避免响应头注入。 */
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename,
                                             @RequestParam(value = "name", required = false) String name) {
        Resource resource = storage.read(filename);
        String display = (name == null || name.isBlank()) ? filename : sanitize(name);
        String encoded = URLEncoder.encode(display, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(storage.contentType(filename)))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore())
                .body(resource);
    }

    private String sanitize(String raw) {
        String clean = raw.replaceAll("[\\r\\n\\t\\\"\\\\/:*?<>|]", "_").trim();
        return clean.isEmpty() ? "document" : clean.substring(0, Math.min(clean.length(), 120));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<Void>> tooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Result.fail(ResultCode.BAD_REQUEST, "文件不能超过 5 MB"));
    }
}
