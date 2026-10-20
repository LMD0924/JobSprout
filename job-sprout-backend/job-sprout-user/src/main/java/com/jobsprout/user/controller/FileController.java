package com.jobsprout.user.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.user.service.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/user/files/images")
@RequiredArgsConstructor
public class FileController {
    private final ImageStorageService storage;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImageStorageService.UploadedImage> upload(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestPart("file") MultipartFile file) {
        if (userId == null || userId <= 0) throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        return Result.success(storage.upload(file));
    }

    /** 图片用于头像、Logo 等展示，可公开读取；上传仍然必须登录。 */
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> image(@PathVariable String filename) {
        Resource resource = storage.read(filename);
        return ResponseEntity.ok()
                .contentType(filename.endsWith(".jpg") ? MediaType.IMAGE_JPEG : MediaType.IMAGE_PNG)
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic())
                .body(resource);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<Void>> tooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Result.fail(ResultCode.BAD_REQUEST, "图片不能超过 5 MB"));
    }
}
