package com.jobsprout.message.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.message.dto.SendMessageDTO;
import com.jobsprout.message.service.ChatService;
import com.jobsprout.message.vo.ChatMessageVO;
import com.jobsprout.message.vo.ChatSessionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 聊天会话与消息接口，身份由 Gateway 注入的 X-User-Id 请求头提供。 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @GetMapping("/sessions")
    public Result<Page<ChatSessionVO>> sessions(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(chatService.getSessions(requireUserId(userId), pageNum, pageSize));
    }

    /** 与指定企业建立（或复用）会话，供职位卡片「沟通」按钮使用。 */
    @PostMapping("/sessions/with-company")
    public Result<ChatSessionVO> withCompany(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam Long companyId) {
        return Result.success(chatService.getOrCreateSessionWithCompany(requireUserId(userId), companyId));
    }

    @GetMapping("/sessions/{id}/messages")
    public Result<Page<ChatMessageVO>> messages(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize) {
        return Result.success(chatService.getMessages(id, requireUserId(userId), pageNum, pageSize));
    }

    @PostMapping("/sessions/{id}/messages")
    public Result<ChatMessageVO> send(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id,
            @Valid @RequestBody SendMessageDTO request) {
        return Result.success(chatService.sendMessage(id, requireUserId(userId), request));
    }

    /** 撤回消息：仅限本人发送后 2 分钟内；content 保留，由前端展示「消息已撤回」。 */
    @PostMapping("/messages/{id}/recall")
    public Result<Void> recall(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id) {
        chatService.recallMessage(id, requireUserId(userId));
        return Result.success();
    }

    /** 结束会话：结束后双方均不能再发消息。 */
    @PostMapping("/sessions/{id}/end")
    public Result<Void> endSession(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id) {
        chatService.endSession(id, requireUserId(userId));
        return Result.success();
    }

    /** 重新开启已结束的会话。 */
    @PostMapping("/sessions/{id}/reopen")
    public Result<Void> reopenSession(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id) {
        chatService.reopenSession(id, requireUserId(userId));
        return Result.success();
    }

    private Long requireUserId(String value) {
        try {
            if (value == null || value.isBlank()) throw new NumberFormatException();
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }
}
