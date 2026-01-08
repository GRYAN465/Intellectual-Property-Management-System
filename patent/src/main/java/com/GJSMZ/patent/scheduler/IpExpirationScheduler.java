package com.GJSMZ.patent.scheduler;

import com.GJSMZ.patent.dto.SendMessageReq;
import com.GJSMZ.patent.entity.IpRenewItem;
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

    /** 一次最多取多少条待续费（足够大即可） */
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

        // 1) 把 <= cutoff 的专利/商标从 agency_state=1 更新成 2
        int updatedTrademark = ipInfoMapper.markExpiringTrademarkToPendingRenew(cutoffDate);
        int updatedPatent = ipInfoMapper.markExpiringPatentToPendingRenew(cutoffDate);
        int updated = updatedTrademark + updatedPatent;

        log.info("[IpExpirationScheduler] daysAhead={}, today={}, cutoff={} => trademarkUpdated={}, patentUpdated={}, totalUpdated={} (agency_state=2)",
                daysAhead, today, cutoff, updatedTrademark, updatedPatent, updated);

        // 你说“不用担心每天重复通知”，所以这里不要求 updated>0 才发送
        // 如果你未来想只对“新变更的”发，可以打开下一行：
        // if (updated <= 0) return;

        // 2) 直接用现有的 selectPendingRenewIp，把 agency_state=2 的专利+商标都取出来
        //    注意：start 是 OFFSET，一定传 0
        //    注意：isAdmin=true 才不会走 XML 的数据权限过滤（避免 userId=null 过滤为空）
        List<IpRenewItem> items = ipInfoMapper.selectPendingRenewIp(
                0,               // start = OFFSET
                notifyPageSize,   // pageSize 给大一点
                null,             // ipName
                null,             // ipId
                null,             // userId
                null,             // deptId
                true,             // isAdmin=true -> 不做权限过滤
                false             // isLeader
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
                // ✅ 只发申请人
                if (it.getApplicantId() == null) {
                    skip++;
                    continue;
                }

                SendMessageReq req = buildRenewNoticeMessage(it, zid);
                messageAppService.sendAndNotify(req);
                ok++;
            } catch (Exception e) {
                fail++;
                String em = e.getMessage();
                if (em == null || em.isBlank()) {
                    em = e.getClass().getName();
                }
                log.warn("[IpExpirationScheduler] notify failed, ipId={}, sourceType={}, err={} ",
                        it.getIpId(), it.getSourceType(), em, e);
            }
        }

        log.info("[IpExpirationScheduler] renew notify done: total={}, ok={}, skip={}, fail={}",
                items.size(), ok, skip, fail);
    }

    private SendMessageReq buildRenewNoticeMessage(IpRenewItem it, ZoneId zid) {
        SendMessageReq req = new SendMessageReq();

        // expirationTime 可能是 java.sql.Date（其 toInstant() 在部分JDK实现会抛 UnsupportedOperationException）
        // 这里统一用安全的格式化方法。
        String expText = formatDate(it.getExpirationTime(), zid);

        long expMillis = toEpochMillisSafe(it.getExpirationTime(), zid);

        // idemKey：稳定可复现（即使你说不担心重复，这样也更安全）
        req.setIdemKey("RENEW:PENDING:" + safe(it.getSourceType()) + ":" + it.getIpId() + ":" + expMillis);

        req.setBizType("RENEW");
        req.setBizId(it.getIpId());
        req.setEventType("FEE_CONFIRM");

        req.setTitle("续费提醒：" + safe(it.getIpName()));
        req.setContent("【" + safe(it.getIpName()) + "】将于 " + expText + " 到期，已进入待续费状态，请尽快处理。");

        // deepLink：按你前端实际路由调整
        req.setDeepLink("/ipRenew");

        req.setPayload(java.util.Map.of(
                "ip_name", safe(it.getIpName()),
                "expiration_time", expText,
                "source_type", safe(it.getSourceType())
        ));

        req.setSenderId(0L);
        req.setPriority(3);

        // ✅ 只发申请人
        req.setReceiverIds(java.util.List.of(it.getApplicantId()));

        return req;
    }

    private String formatDate(Date d, ZoneId zid) {
        if (d == null) return "（未知）";
        try {
            // java.sql.Date 在部分实现中不支持 toInstant()
            if (d instanceof java.sql.Date) {
                return ((java.sql.Date) d).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            return d.toInstant().atZone(zid).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            // 兜底：尽量不要让格式化失败影响整个通知
            return d.toString();
        }
    }

    private long toEpochMillisSafe(Date d, ZoneId zid) {
        if (d == null) return 0L;
        try {
            if (d instanceof java.sql.Date) {
                // DATE 没有时分秒，按当天 00:00:00 计算即可（用于 idemKey 稳定性）
                return ((java.sql.Date) d).toLocalDate().atStartOfDay(zid).toInstant().toEpochMilli();
            }
            return d.getTime();
        } catch (Exception e) {
            return 0L;
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
