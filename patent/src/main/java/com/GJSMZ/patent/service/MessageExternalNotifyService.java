package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.SendMessageReq;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageExternalNotifyService {

    private final SysUserMapper sysUserMapper;
    private final MailNotifyService mailNotifyService;

    /**
     * 入库成功后异步通知：有邮箱发邮箱
     */
    @Async
    public void notifyAsync(SendMessageReq req) {
        if (req == null || req.getReceiverIds() == null || req.getReceiverIds().isEmpty()) return;

        // 直接批量按主键查
        List<SysUser> users = sysUserMapper.selectBatchIds(req.getReceiverIds());

        String subject = "【知识产权系统】" + safe(req.getTitle());

        for (SysUser u : users) {
            // 1) 邮件
            if (notBlank(u.getEmail())) {
                try {
                    String mailText = buildMailText(u, req);
                    mailNotifyService.sendText(u.getEmail(), subject, mailText);
                } catch (Exception e) {
                    log.warn("mail send failed, uid={}, email={}, err={}", u.getUserId(), u.getEmail(), e.getMessage());
                }
            }
        }
    }

    private String buildMailText(SysUser u, SendMessageReq req) {
        StringBuilder sb = new StringBuilder();
        sb.append(u.getRealName() == null ? "你好" : (u.getRealName() + "，你好")).append("\n\n");
        sb.append("你收到一条新的站内消息：\n");
        sb.append("标题：").append(safe(req.getTitle())).append("\n");
        if (notBlank(req.getContent())) {
            sb.append("内容：").append(req.getContent()).append("\n");
        }
        if (notBlank(req.getDeepLink())) {
            sb.append("\n处理入口：").append(req.getDeepLink()).append("\n");
        }
        sb.append("\n—— 知识产权管理系统");
        return sb.toString();
    }

    private boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String shortText(String s, int max) {
        if (s == null) return "";
        String t = s.trim();
        return t.length() <= max ? t : t.substring(0, max) + "...";
    }
}
