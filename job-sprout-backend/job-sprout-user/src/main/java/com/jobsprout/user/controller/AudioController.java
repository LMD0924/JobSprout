package com.jobsprout.user.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.user.service.AudioStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** 聊天语音上传与播放。需登录，网关统一鉴权。 */
@RestController
@RequestMapping("/api/user/files/audio")
@RequiredArgsConstructor
public class AudioController {
    private final AudioStorageService storage;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<AudioStorageService.UploadedAudio> upload(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "duration", required = false) Integer duration) {
        if (userId == null || userId <= 0) throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        return Result.success(storage.upload(file, duration));
    }

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> play(@PathVariable String filename) {
        Resource resource = storage.read(filename);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(storage.contentType(filename)))
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .cacheControl(CacheControl.noCache())
                .body(resource);
    }
}
