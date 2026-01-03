package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.GeRenShDTO;
import com.GJSMZ.patent.dto.GeRenXuDTO;
import com.GJSMZ.patent.dto.UserStatsDTO;
import com.GJSMZ.patent.dto.Resp;
import com.GJSMZ.patent.entity.DeptUserRelation;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.IpRenewRecord;
import com.GJSMZ.patent.mapper.*;
import com.GJSMZ.patent.service.UserShowService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.GJSMZ.patent.entity.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wzt
 */
@Service
public class UserShowServiceImpl implements UserShowService {

    @Resource
    private DeptUserRelationMapper deptUserRelationMapper;
    @Resource
    private SysDeptMapper sysDeptMapper;
    @Resource
    private IpPatentMapper ipPatentMapper;
    @Resource
    private IpCopyrightMapper ipCopyrightMapper;
    @Resource
    private IpTrademarkMapper ipTrademarkMapper;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private IpRenewRecordMapper ipRenewRecordMapper;
    @Resource
    private IpApplicationSubmitMapper ipApplicationSubmitMapper;


    @Override
    public Resp<UserStatsDTO> getPersonalStats(Integer userId) {
        UserStatsDTO dto = new UserStatsDTO();

        // 1. 统计个人申请总数：ip_application_submit表中applicant_id匹配userId的记录总数
        int personalApplyCount = calculatePersonalApplyCount(userId);
        dto.setPersonalApplyCount(personalApplyCount);

        // 2. 统计个人续费总金额：ip_renew_record表中renew_user_id匹配userId的renew_amount总和
        BigDecimal personalRenewAmount = calculatePersonalRenewAmount(userId);
        dto.setPersonalRenewAmount(personalRenewAmount);

        // 3. 统计团队申请总数：先查用户所属部门，再统计部门下所有申请记录
        int teamApplyCount = calculateTeamApplyCount(userId);
        dto.setTeamApplyCount(teamApplyCount);

        return Resp.success(dto);
    }
    /**
     * 统计个人申请总数（ip_application_submit.applicant_id = userId）
     * @param userId 目标用户ID
     * @return 个人申请记录总数
     */
    private int calculatePersonalApplyCount(Integer userId) {
        if (userId == null) {
            return 0;
        }
        QueryWrapper<IpApplicationSubmit> wrapper = new QueryWrapper<>();
        wrapper.eq("applicant_id", userId);
        return Math.toIntExact(ipApplicationSubmitMapper.selectCount(wrapper));
    }
    /**
     * 统计个人续费总金额（ip_renew_record.renew_user_id = userId 的 renew_amount 总和）
     * @param userId 目标用户ID
     * @return 个人续费总金额
     */
    private BigDecimal calculatePersonalRenewAmount(Integer userId) {
        if (userId == null) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<IpRenewRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("renew_user_id", userId)
                .select("SUM(renew_amount) as total");

        List<Object> resultList = ipRenewRecordMapper.selectObjs(wrapper);
        // 空值安全处理，符合现有代码风格
        if (resultList == null || resultList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Object sumObj = resultList.get(0);
        return sumObj == null ? BigDecimal.ZERO :
                (sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO);
    }
    /**
     * 统计团队申请总数：先查用户所属部门，再统计部门下所有申请记录
     * @param userId 目标用户ID
     * @return 团队申请记录总数
     */
    private int calculateTeamApplyCount(Integer userId) {
        if (userId == null) {
            return 0;
        }

        // 1. 从dept_user_relation表查询该用户所属的所有部门ID
        QueryWrapper<DeptUserRelation> deptWrapper = new QueryWrapper<>();
        deptWrapper.eq("user_id", userId)
                .select("dept_id");
        List<Object> deptIdList = deptUserRelationMapper.selectObjs(deptWrapper);

        if (deptIdList == null || deptIdList.isEmpty()) {
            return 0;
        }

        // 2. 统计ip_application_submit表中apply_dept_id在部门ID列表中的记录总数
        QueryWrapper<IpApplicationSubmit> applyWrapper = new QueryWrapper<>();
        applyWrapper.in("apply_dept_id", deptIdList);
        return Math.toIntExact(ipApplicationSubmitMapper.selectCount(applyWrapper));
    }


    @Override
    public Resp<GeRenShDTO> getGeRenSh(Integer userId) {
        GeRenShDTO dto = new GeRenShDTO();

        // 1. 查询个人所有申请记录并封装为ApplyItem列表（含排序）
        List<GeRenShDTO.ApplyItem> applyItemList = calculatePersonalApplyItemList(userId);
        dto.setData(applyItemList);

        // 2. 统计待审批数量（approvalStatus=2）
        Integer pendingCount = calculatePendingCount(applyItemList);
        dto.setPendingCount(pendingCount);

        // 3. 统计已驳回数量（approvalStatus=3）
        Integer rejectedCount = calculateRejectedCount(applyItemList);
        dto.setRejectedCount(rejectedCount);

        return Resp.success(dto);
    }
    /**
     * 查询个人所有申请记录，封装为ApplyItem列表并按approvalStatus（1-4）排序
     * @param userId 目标用户ID
     * @return 排序后的ApplyItem列表
     */
    private List<GeRenShDTO.ApplyItem> calculatePersonalApplyItemList(Integer userId) {
        List<GeRenShDTO.ApplyItem> applyItemList = new ArrayList<>();
        if (userId == null) {
            return applyItemList;
        }

        // 1. 筛选ip_application_submit表中applicant_id匹配userId的所有记录
        QueryWrapper<IpApplicationSubmit> wrapper = new QueryWrapper<>();
        wrapper.eq("applicant_id", userId);
        List<IpApplicationSubmit> submitList = ipApplicationSubmitMapper.selectList(wrapper);

        if (submitList.isEmpty()) {
            return applyItemList;
        }

        // 2. 遍历封装为ApplyItem对象
        for (IpApplicationSubmit submit : submitList) {
            GeRenShDTO.ApplyItem applyItem = new GeRenShDTO.ApplyItem();

            // 封装产权名称（对应ip_name）
            applyItem.setPropertyName(submit.getIpName());

            // 封装产权分类（ip_type转换：1=专利，2=商标，3=著作权）
            String propertyType = convertIpTypeToName(submit.getIpType());
            applyItem.setPropertyType(propertyType);

            // 封装审批状态（对应current_step）
            applyItem.setApprovalStatus(submit.getCurrentStep());

            applyItemList.add(applyItem);
        }

        // 3. 按approvalStatus升序排序（1→2→3→4），符合需求
        return applyItemList.stream()
                .sorted(Comparator.comparingInt(GeRenShDTO.ApplyItem::getApprovalStatus))
                .collect(Collectors.toList());
    }
    /**
     * 转换IP类型编码为中文名称（1=专利，2=商标，3=著作权）
     * @param ipType IP类型编码
     * @return 中文产权分类名称
     */
    private String convertIpTypeToName(Integer ipType) {
        if (ipType == null) {
            return "未知类型";
        }
        switch (ipType) {
            case 1:
                return "专利";
            case 2:
                return "商标";
            case 3:
                return "著作权";
            default:
                return "未知类型";
        }
    }
    /**
     * 统计待审批数量（approvalStatus=2）
     * @param applyItemList 个人申请项列表
     * @return 待审批记录总数
     */
    private Integer calculatePendingCount(List<GeRenShDTO.ApplyItem> applyItemList) {
        if (applyItemList == null || applyItemList.isEmpty()) {
            return 0;
        }

        // 传统循环统计状态为2的记录数，符合代码风格
        int pendingCount = 0;
        for (GeRenShDTO.ApplyItem item : applyItemList) {
            // 空值安全判断，避免approvalStatus为null导致空指针
            if (item.getApprovalStatus() != null && item.getApprovalStatus() == 2) {
                pendingCount++;
            }
        }

        return pendingCount;
    }
    /**
     * 统计已驳回数量（approvalStatus=3）
     * @param applyItemList 个人申请项列表
     * @return 已驳回记录总数
     */
    private Integer calculateRejectedCount(List<GeRenShDTO.ApplyItem> applyItemList) {
        if (applyItemList == null || applyItemList.isEmpty()) {
            return 0;
        }

        // 传统循环统计状态为3的记录数，与待审批统计逻辑保持一致
        int rejectedCount = 0;
        for (GeRenShDTO.ApplyItem item : applyItemList) {
            // 空值安全判断，避免approvalStatus为null导致空指针
            if (item.getApprovalStatus() != null && item.getApprovalStatus() == 3) {
                rejectedCount++;
            }
        }

        return rejectedCount;
    }

    @Override
    public Resp<GeRenXuDTO> getGeRenXu(Integer userId) {
        GeRenXuDTO dto = new GeRenXuDTO();

        // 1. 查询个人所有续费相关记录，封装为RenewItem列表
        List<GeRenXuDTO.RenewItem> renewItemList = calculatePersonalRenewItemList(userId);
        dto.setData(renewItemList);

        // 2. 统计待续费数量（renewStatus=2）
        Integer pendingCount = calculateRenewPendingCount(renewItemList);
        dto.setPendingCount(pendingCount);

        // 3. 统计撤销数量（renewStatus=3）
        Integer cancelledCount = calculateRenewCancelledCount(renewItemList);
        dto.setCancelledCount(cancelledCount);

        return Resp.success(dto);
    }

    /**
     * 查询个人所有续费相关记录，封装为RenewItem列表
     * @param userId 目标用户ID
     * @return 封装后的RenewItem列表
     */
    private List<GeRenXuDTO.RenewItem> calculatePersonalRenewItemList(Integer userId) {
        List<GeRenXuDTO.RenewItem> renewItemList = new ArrayList<>();
        if (userId == null) {
            return renewItemList;
        }

        // 1. 筛选ip_application_submit表中applicant_id匹配userId的所有记录（与getGeRenSh逻辑一致）
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.eq("applicant_id", userId);
        List<IpApplicationSubmit> submitList = ipApplicationSubmitMapper.selectList(submitWrapper);

        if (submitList.isEmpty()) {
            return renewItemList;
        }

        // 2. 遍历每个申请记录，按ip_type关联对应知识产权表
        for (IpApplicationSubmit submit : submitList) {
            Long applicationId = submit.getApplicationId();
            Integer ipType = submit.getIpType();
            if (applicationId == null || ipType == null) {
                continue;
            }

            // 按IP类型查询对应知识产权表，获取agency_state和ip_name
            String propertyName = null;
            Integer agencyState = null;
            switch (ipType) {
                case 1: // 专利表
                    IpPatent patent = ipPatentMapper.selectById(applicationId);
                    if (patent != null) {
                        propertyName = patent.getIpName();
                        agencyState = patent.getAgencyState();
                    }
                    break;
                case 2: // 商标表
                    IpTrademark trademark = ipTrademarkMapper.selectById(applicationId);
                    if (trademark != null) {
                        propertyName = trademark.getIpName();
                        agencyState = trademark.getAgencyState();
                    }
                    break;
                case 3: // 著作权表
                    IpCopyright copyright = ipCopyrightMapper.selectById(applicationId);
                    if (copyright != null) {
                        propertyName = copyright.getIpName();
                        agencyState = copyright.getCopyrightState();
                    }
                    break;
                default:
                    continue;
            }

            // 知识产权记录不存在则跳过
            if (propertyName == null || agencyState == null) {
                continue;
            }

            // 3. 封装RenewItem对象
            GeRenXuDTO.RenewItem renewItem = new GeRenXuDTO.RenewItem();
            renewItem.setPropertyName(propertyName);
            renewItem.setRenewStatus(agencyState); // renewStatus直接对应agency_state/copyright_state

            // 4. 处理续费截止日期（renewDeadline）
            String renewDeadline = calculateRenewDeadline(applicationId, agencyState);
            renewItem.setRenewDeadline(renewDeadline);

            renewItemList.add(renewItem);
        }

        return renewItemList;
    }

    /**
     * 计算续费截止日期
     * @param applicationId 申请ID（关联ip_renew_record的ip_id）
     * @param agencyState 产权状态（1/3=无，2=关联查询renew_until）
     * @return 格式化后的续费截止日期
     */
    private String calculateRenewDeadline(Long applicationId, Integer agencyState) {
        // 状态1或3，默认返回“无”
        if (agencyState == 1 || agencyState == 3) {
            return "无";
        }

        // 状态2，关联ip_renew_record表查询renew_until
        if (agencyState == 2 && applicationId != null) {
            QueryWrapper<IpRenewRecord> renewWrapper = new QueryWrapper<>();
            renewWrapper.eq("ip_id", applicationId);
            List<IpRenewRecord> renewList = ipRenewRecordMapper.selectList(renewWrapper);

            // 处理查询结果，提取renew_until
            if (!renewList.isEmpty()) {
                IpRenewRecord renewRecord = renewList.get(0); // 取第一条关联记录（可根据业务调整）
                String renewUntil = String.valueOf(renewRecord.getRenewUntil());
                if (renewUntil != null && !renewUntil.trim().isEmpty()) {
                    return renewUntil;
                }
            }

            // 未找到记录或字段为空，返回“未设定”
            return "未设定";
        }

        // 其他未知状态，返回“无”
        return "错误";
    }

    /**
     * 统计待续费数量（renewStatus=2）
     * @param renewItemList 个人续费项列表
     * @return 待续费记录总数
     */
    private Integer calculateRenewPendingCount(List<GeRenXuDTO.RenewItem> renewItemList) {
        if (renewItemList == null || renewItemList.isEmpty()) {
            return 0;
        }

        // 传统循环统计，符合代码风格
        int pendingCount = 0;
        for (GeRenXuDTO.RenewItem item : renewItemList) {
            if (item.getRenewStatus() != null && item.getRenewStatus() == 2) {
                pendingCount++;
            }
        }

        return pendingCount;
    }

    /**
     * 统计撤销数量（renewStatus=3）
     * @param renewItemList 个人续费项列表
     * @return 撤销记录总数
     */
    private Integer calculateRenewCancelledCount(List<GeRenXuDTO.RenewItem> renewItemList) {
        if (renewItemList == null || renewItemList.isEmpty()) {
            return 0;
        }

        // 传统循环统计，与待续费统计逻辑保持一致
        int cancelledCount = 0;
        for (GeRenXuDTO.RenewItem item : renewItemList) {
            if (item.getRenewStatus() != null && item.getRenewStatus() == 3) {
                cancelledCount++;
            }
        }

        return cancelledCount;
    }
}
