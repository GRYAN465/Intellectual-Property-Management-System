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

        int updatedTrademark = ipInfoMapper.markExpiringTrademarkToPendingRenew(cutoffDate);
        int updatedPatent = ipInfoMapper.markExpiringPatentToPendingRenew(cutoffDate);
        int updated = updatedTrademark + updatedPatent;

        log.info("[IpExpirationScheduler] daysAhead={}, today={}, cutoff={} => trademarkUpdated={}, patentUpdated={}, totalUpdated={} (agency_state=2)",
                daysAhead, today, cutoff, updatedTrademark, updatedPatent, updated);
    }
}
