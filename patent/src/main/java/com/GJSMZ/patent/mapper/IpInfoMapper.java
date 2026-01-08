package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.IpRenewItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.GJSMZ.patent.dto.RenewNoticeItem;
import java.util.Date;
import java.util.List;

@Mapper
public interface IpInfoMapper {

    /**
     * 分页查询待续费知识产权（专利+商标）
     */
    List<IpRenewItem> selectPendingRenewIp(
            @Param("start") Integer start,
            @Param("pageSize") Integer pageSize,
            @Param("ipName") String ipName,
            @Param("ipId") Long ipId,
            @Param("userId") Long userId,
            @Param("deptId") Long deptId,
            @Param("isAdmin") Boolean isAdmin,
            @Param("isLeader") Boolean isLeader
    );

    /**
     * 查询待续费知识产权总数（用于分页）
     */
    Long selectPendingRenewIpCount(
            @Param("ipName") String ipName,
            @Param("ipId") Long ipId,
            @Param("userId") Long userId,
            @Param("deptId") Long deptId,
            @Param("isAdmin") Boolean isAdmin,
            @Param("isLeader") Boolean isLeader
    );

    /**
     * 根据 ipId 查询续费页面详情（用于弹窗回显）
     */
    IpRenewItem selectIpById(@Param("ipId") Long ipId);

    /**
     * 续费后更新到期日：根据来源表（PATENT/TRADEMARK）更新对应的到期字段。
     */
    int updateExpireDateAfterRenew(
            @Param("ipId") Long ipId,
            @Param("sourceType") String sourceType,
            @Param("expirationTime") Date expirationTime
    );

    /**
     * 定时任务：将到期日 <= cutoff 的商标标记为待续费（agency_state=2）。
     */
    int markExpiringTrademarkToPendingRenew(@Param("cutoff") Date cutoff);

    /**
     * 定时任务：将到期日 <= cutoff 的专利标记为待续费（agency_state=2）。
     */
    int markExpiringPatentToPendingRenew(@Param("cutoff") Date cutoff);

    /**
     * 兼容旧方法名（不推荐再用）：原实现企图在一个 update 中执行两条 SQL，容易报错。
     */
    int markExpiringToPendingRenew(@Param("cutoff") Date cutoff);

    List<RenewNoticeItem> selectRenewNoticeItems(
            @Param("from") Date from,
            @Param("to") Date to
    );
}