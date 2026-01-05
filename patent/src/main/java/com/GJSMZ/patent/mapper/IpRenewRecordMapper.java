package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.IpRenewRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IpRenewRecordMapper extends BaseMapper<IpRenewRecord> {
    /**
     * 新增续费记录
     */
    int insertRenewRecord(IpRenewRecord ipRenewRecord);

    /**
     * 分页查询续费记录
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param ipName 模糊查询：知识产权名称（可选）
     * @param ipId 精确查询：知识产权编号（可选）
     * @param renewTime 时间筛选：续费日期（可选）
     */
    List<IpRenewRecord> selectRenewRecordPage(
            @Param("pageNum") Integer pageNum,
            @Param("pageSize") Integer pageSize,
            @Param("ipName") String ipName,
            @Param("ipId") Long ipId,
            @Param("renewTime") String renewTime,
            @Param("userId") Long userId,
            @Param("deptId") Long deptId,
            @Param("isAdmin") Boolean isAdmin,
            @Param("isLeader") Boolean isLeader
    );

    /**
     * 查询续费记录总数（用于分页）
     */
    Long selectRenewRecordCount(
            @Param("ipName") String ipName,
            @Param("ipId") Long ipId,
            @Param("renewTime") String renewTime,
            @Param("userId") Long userId,
            @Param("deptId") Long deptId,
            @Param("isAdmin") Boolean isAdmin,
            @Param("isLeader") Boolean isLeader
    );

    /**
     * 批量查询续费记录（用于导出Excel）
     */
    List<IpRenewRecord> selectRenewRecordExport(
            @Param("ipName") String ipName,
            @Param("ipId") Long ipId,
            @Param("renewTime") String renewTime,
            @Param("userId") Long userId,
            @Param("deptId") Long deptId,
            @Param("isAdmin") Boolean isAdmin,
            @Param("isLeader") Boolean isLeader
    );
}
