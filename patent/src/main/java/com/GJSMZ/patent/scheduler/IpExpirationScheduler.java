package com.GJSMZ.patent.scheduler;

import com.GJSMZ.patent.mapper.IpInfoMapper;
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
 *
 * 规则：
 * - 当到期日(expire_date) 距离当前日期 <= N 天 且 agency_state=1(正常) 时，自动更新为 2(未过期待缴费)。
 *
 * 说明：
 * - expire_date 在库里是 DATE（不含时分秒），这里以“截止日当天 23:59:59”作为包含性边界。
 * - 显式使用配置的 ZoneId（默认 Asia/Shanghai）避免时区导致日期偏移。
 */
@Component
public class IpExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(IpExpirationScheduler.class);

    private final IpInfoMapper ipInfoMapper;

    @Value("${ip-renew.days-ahead:30}")
    private int daysAhead;

    @Value("${ip-renew.zone-id:Asia/Shanghai}")
    private String zoneId;

    public IpExpirationScheduler(IpInfoMapper ipInfoMapper) {
        this.ipInfoMapper = ipInfoMapper;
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

        int updated = ipInfoMapper.markExpiringToPendingRenew(cutoffDate);
        log.info("[IpExpirationScheduler] daysAhead={}, today={}, cutoff={} => updated {} rows to agency_state=2", daysAhead, today, cutoff, updated);
    }
}
