package com.GJSMZ.patent.scheduler;

import com.GJSMZ.patent.entity.IpRenewItem;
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
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Component
public class IpExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(IpExpirationScheduler.class);

    private final IpInfoMapper ipInfoMapper;
    private final MessageAppService messageAppService;

    @Value("${ip-renew.days-ahead:30}")
    private int daysAhead;

    @Value("${ip-renew.zone-id:Asia/Shanghai}")
    private String zoneId;

    @Value("${ip-renew.notify-page-size:5000}")
    private int notifyPageSize;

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

        // 1) 先把 <= cutoff 的专利/商标从 agency_state=1 更新成 2
        int updatedTrademark = ipInfoMapper.markExpiringTrademarkToPendingRenew(cutoffDate);
        int updatedPatent = ipInfoMapper.markExpiringPatentToPendingRenew(cutoffDate);
        int updated = updatedTrademark + updatedPatent;

        log.info("[IpExpirationScheduler] daysAhead={}, today={}, cutoff={} => trademarkUpdated={}, patentUpdated={}, totalUpdated={} (agency_state=2)",
                daysAhead, today, cutoff, updatedTrademark, updatedPatent, updated);

        // 你说“不用担心每天重复通知”，那这里就不做 updated==0 的 return 了
        // 如果你想：只有发生更新才发通知，就打开下面这一行：
        // if (updated <= 0) return;

        // 2) 直接用你已有的 selectPendingRenewIp 查询所有待续费（agency_state=2）的专利+商标
        //    关键：start 是 OFFSET，不是 page；这里必须传 0
        //    同时：isAdmin=true 才不会走 XML 的数据权限过滤（避免 userId=null 时被过滤为空）
        int start = 0;
        List<IpRenewItem> items = ipInfoMapper.selectPendingRenewIp(
                start,
                notifyPageSize,
                null,   // ipName
                null,   // ipId
                null,   // userId
                null,   // deptId
                true,   // isAdmin: 管理员视角=看全部（绕开 XML 权限过滤）
                false   // isLeader
        );

        if (items == null || items.isEmpty()) {
            log.info("[IpExpirationScheduler] no pending renew items found (agency_state=2).");
            return;
        }

        // 3) 循环发通知（站内入库 + 异步短信/邮箱）
        int ok = 0;
        int skip = 0;
        int fail = 0;

        for (IpRenewItem it : items) {
            try {
                // ✅ 你最新要求：接收人只发申请人
                if (it.getApplicantId() == null) {
                    skip++;
                    continue;
                }

                SendMessageReq req = buildRenewNoticeMessage(it);
                messageAppService.sendAndNotify(req);
                ok++;
            } catch (Exception e) {
                fail++;
                log.warn("[IpExpirationScheduler] notify failed, ipId={}, sourceType={}, err={}",
                        safeIpId(it), safeSourceType(it), e.getMessage());
            }
        }

        log.info("[IpExpirationScheduler] renew notify done: total={}, ok={}, skip={}, fail={}",
                items.size(), ok, skip, fail);
    }

    private SendMessageReq buildRenewNoticeMessage(IpRenewItem it) {
        SendMessageReq req = new SendMessageReq();

        // idemKey：建议稳定可复现（你说不担心重复也没关系）
        // 用 ipId + sourceType + expirationTime 来区分
        long expMillis = (it.getExpirationTime() == null) ? 0L : it.getExpirationTime().getTime();
        req.setIdemKey("RENEW:PENDING:" + safeSourceType(it) + ":" + safeIpId(it) + ":" + expMillis);

        req.setBizType("RENEW");
        req.setBizId(it.getIpId()); // ip_id 就是 application_id
        req.setEventType("RENEW_TODO");
        req.setTitle("续费提醒：" + nullToEmpty(it.getIpName()));

        String expText = formatDate(it.getExpirationTime());
        req.setContent("【" + nullToEmpty(it.getIpName()) + "】将于 " + expText + " 到期，已进入待续费状态，请尽快处理。");

        // deepLink：按你前端实际路由调整
        req.setDeepLink("/renew?ipId=" + safeIpId(it));

        req.setPayload(java.util.Map.of(
                "ip_name", nullToEmpty(it.getIpName()),
                "expiration_time", expText,
                "source_type", safeSourceType(it)
        ));

        req.setSenderId(0L);
        req.setPriority(3);

        // ✅ 只发申请人（你要求）
        req.setReceiverIds(java.util.List.of(it.getApplicantId()));

        return req;
    }

    private String formatDate(Date d) {
        if (d == null) return "（未知）";
        // 简单格式化：yyyy-MM-dd
        return d.toInstant()
                .atZone(ZoneId.of(zoneId))
                .toLocalDate()
                .format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    private Long safeIpId(IpRenewItem it) {
        return it == null ? null : it.getIpId();
    }

    private String safeSourceType(IpRenewItem it) {
        return it == null || it.getSourceType() == null ? "UNKNOWN" : it.getSourceType();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
