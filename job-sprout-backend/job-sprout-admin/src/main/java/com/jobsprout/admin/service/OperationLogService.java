package com.jobsprout.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.admin.entity.OperationLog;
import com.jobsprout.admin.mapper.OperationLogMapper;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OperationLogService {
    private final OperationLogMapper mapper;

    /** 业务写入和日志使用同一事务：日志失败则业务回滚，避免成功却没有留痕。 */
    @Transactional(rollbackFor = Exception.class)
    public void execute(String action, String targetType, Long targetId, String detail, Runnable operation) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        HttpServletRequest request = attrs.getRequest();
        if (!"ADMIN".equalsIgnoreCase(request.getHeader("X-Role"))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅管理员可操作");
        }
        Long operatorId;
        try {
            operatorId = Long.valueOf(request.getHeader("X-User-Id"));
        } catch (RuntimeException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        String username = mapper.findUsername(operatorId);
        if (username == null) throw new BusinessException(ResultCode.UNAUTHORIZED, "账号不存在");
        long startedAt = System.nanoTime();
        operation.run();
        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOperatorName(username);
        log.setRole("ADMIN");
        log.setOperation(action);
        log.setModule(targetType);
        log.setRequestParam((targetId == null ? "" : "目标 ID=" + targetId + "；") + detail);
        log.setRequestMethod(request.getMethod());
        // 只记录路径，不记录可能携带令牌或敏感信息的查询字符串。
        String uri = request.getRequestURI();
        log.setRequestUrl(uri.substring(0, Math.min(uri.length(), 500)));
        log.setStatus(1);
        log.setCostTime((System.nanoTime() - startedAt) / 1_000_000);
        // 网关覆盖此头，避免将客户端自报的 IP 作为审计依据。
        String ip = request.getHeader("X-Client-IP");
        if (ip == null) ip = request.getRemoteAddr();
        log.setIp(ip.substring(0, Math.min(ip.length(), 50)));
        log.setCreateTime(LocalDateTime.now());
        mapper.insert(log);
    }

    public Page<OperationLog> page(long pageNum, long pageSize, String search) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) {
            throw new BusinessException("分页参数不合法，每页最多 100 条");
        }
        LambdaQueryWrapper<OperationLog> query = new LambdaQueryWrapper<>();
        if (search != null && !search.isBlank()) {
            String keyword = search.trim();
            if (keyword.length() > 100) throw new BusinessException("搜索关键词过长");
            query.and(q -> q.like(OperationLog::getOperatorName, keyword)
                    .or().like(OperationLog::getOperation, keyword)
                    .or().like(OperationLog::getModule, keyword));
        }
        query.orderByDesc(OperationLog::getCreateTime).orderByDesc(OperationLog::getId);
        return mapper.selectPage(new Page<>(pageNum, pageSize), query);
    }
}
