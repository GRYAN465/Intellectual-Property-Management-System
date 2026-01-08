package com.GJSMZ.patent.scheduler;

import com.GJSMZ.patent.dto.SendMessageReq;
import com.GJSMZ.patent.mapper.IpInfoMapper;
import com.GJSMZ.patent.service.MessageAppService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 定时任务：自动检测专利/商标到期状态。
 */
@Component
public class IpExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(IpExpirationScheduler.class);

    private final IpInfoMapper ipInfoMapper;

    private final MessageAppService messageAppService;

    @Value("${ip-renew.days-ahead:30}")
    private int daysAhead;

    @Value("${ip-renew.zone-id:Asia/Shanghai}")
    private String zoneId;

    public IpExpirationScheduler(IpInfoMapper ipInfoMapper, MessageAppService messageAppService) {
        this.ipInfoMapper = ipInfoMapper;
        this.messageAppService = messageAppService;
    }

    /**
     * 每天凌晨 1 点执行（可配置）
     */
    @Scheduled(cron = "${ip-renew.cron:0 0 1 * * *}")
    public void markExpiringIpAsPendingRenew() {
        ZoneId zid = ZoneId.of(zoneId);
        LocalDate today = LocalDate.now(zid);
        LocalDate cutoff = today.plusDays(daysAhead);

        Date cutoffDate = Date.from(cutoff.atTime(LocalTime.MAX).atZone(zid).toInstant());

        // ✅ 记录本次任务的时间窗口（给 SQL 用）
        Date windowStart = new Date(System.currentTimeMillis() - 5 * 60 * 1000L); // 往前5分钟兜底
        int updatedTrademark = ipInfoMapper.markExpiringTrademarkToPendingRenew(cutoffDate);
        int updatedPatent = ipInfoMapper.markExpiringPatentToPendingRenew(cutoffDate);
        Date windowEnd = new Date();

        int updated = updatedTrademark + updatedPatent;
        log.info("[IpExpirationScheduler] daysAhead={}, today={}, cutoff={} => trademarkUpdated={}, patentUpdated={}, totalUpdated={}",
                daysAhead, today, cutoff, updatedTrademark, updatedPatent, updated);

        if (updated <= 0) return;

        // ✅ 查出“刚被标记为待续费”的记录
        var items = ipInfoMapper.selectRenewNoticeItems(windowStart, windowEnd);
        if (items == null || items.isEmpty()) return;

        // ✅ 发消息（站内 + 异步短信/邮箱）
        for (var it : items) {
            try {
                SendMessageReq req = buildRenewNoticeMessage(it);
                messageAppService.sendAndNotify(req);
            } catch (Exception e) {
                log.warn("[IpExpirationScheduler] send renew notice failed, ipId={}, err={}", it.getIpId(), e.getMessage());
            }
        }
    }

    private SendMessageReq buildRenewNoticeMessage(com.GJSMZ.patent.dto.RenewNoticeItem it) {
        SendMessageReq req = new SendMessageReq();

        // 幂等键：同一条ip同一天只要被标记一次就足够
        req.setIdemKey("RENEW:PENDING:" + it.getSourceType() + ":" + it.getIpId() + ":" + it.getExpirationTime().getTime());

        req.setBizType("RENEW");
        req.setBizId(it.getIpId());
        req.setEventType("FEE_CONFIRM");
        req.setTitle("续费提醒：" + it.getIpName());
        req.setContent("【" + it.getIpName() + "】将于 " + it.getExpirationTime() + " 到期，已进入待续费状态，请尽快处理。");
        req.setDeepLink("/renew?ipId=" + it.getIpId()); // 按你前端实际路由调整
        req.setSenderId(0L);
        req.setPriority(3);

        // 接收人：只发给申请人
        if (it.getApplicantId() == null) {
            // 没申请人就不发（可记录日志）
            return null; // 或者 throw / log 后 return
        }
        req.setReceiverIds(java.util.List.of(it.getApplicantId()));

        req.setPayload(java.util.Map.of(
                "ip_name", it.getIpName(),
                "source_type", it.getSourceType(),
                "expiration_time", String.valueOf(it.getExpirationTime()),
                "dept_name", it.getDeptName() == null ? "" : it.getDeptName()
        ));

        return req;
    }
}

