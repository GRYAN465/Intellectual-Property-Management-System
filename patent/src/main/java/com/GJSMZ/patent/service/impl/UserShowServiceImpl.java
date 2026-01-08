package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.*;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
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

        // 4. 判断是否为管理员（查询sys_dept的leader_id是否匹配userId）
        Integer isAdmin = calculateIsAdmin2(userId);
        dto.setIsAdmin(isAdmin);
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
    /**
     * 新增工具方法：判断用户是否为管理员
     * 逻辑：查询sys_dept表所有leader_id字段，是否存在与userId一致的记录
     * @param userId 目标用户ID
     * @return 1=是管理员（存在匹配的leader_id），0=不是管理员（无匹配记录）
     */
    private Integer calculateIsAdmin(Integer userId) {
        // 空值安全处理，userId为null直接返回0（非管理员）
        if (userId == null) {
            return 0;
        }

        // 构建查询条件：查询sys_dept表中leader_id = userId的记录
        QueryWrapper<SysDept> wrapper = new QueryWrapper<>();
        wrapper.eq("leader_id", userId)
                .select("dept_id");
        // 仅查询id字段，减少数据查询量，提升性能

        // 统计匹配记录数（存在任意一条即视为管理员）
        long matchCount = sysDeptMapper.selectCount(wrapper);

        // 存在匹配记录返回1（管理员），无匹配返回0（非管理员）
        return matchCount > 0 ? 1 : 0;
    }
    private Integer calculateIsAdmin2(Integer userId) {
        // 空值安全处理，userId为null直接返回0（非管理员）
        if (userId == null) {
            return 0;
        }

        try {
            QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                    .select("role_code");

            // 查询用户的role_code（根据实际项目选择mapper/service调用方式）
            Integer code = sysUserMapper.selectObjs(wrapper).stream()
                    .map(obj -> (Integer) obj)
                    .findFirst()
                    .orElse(null);

            // 判断role_code是否为2：是则返回1（管理员），否则返回0（非管理员）
            return code != null && code == 2 ? 1 : 0;
        } catch (Exception e) {
            // 异常兜底：查询出错时默认返回0（非管理员），避免程序中断
            // 可根据实际需求添加日志打印
            // log.error("查询用户角色失败，userId:{}", userId, e);
            return 0;
        }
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

        Integer waitingCount = calculateWaitingCount(applyItemList);
        dto.setWaitingCount(waitingCount);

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

            // 封装产权ID和原始类型
            applyItem.setApplicationId(submit.getApplicationId());
            applyItem.setIpType(submit.getIpType());

            // 封装产权名称（对应ip_name）
            applyItem.setPropertyName(submit.getIpName());

            // 封装产权分类（ip_type转换：1=专利，2=商标，3=著作权）
            String propertyType = convertIpTypeToName(submit.getIpType());
            applyItem.setPropertyType(propertyType);

            // 封装审批状态（对应current_step）
            applyItem.setApprovalStatus(submit.getCurrentStep());

            applyItemList.add(applyItem);
        }

        // 3. 按approvalStatus自定义顺序排序：5 → 3 → 2 → 1 → 4
        // 定义自定义排序优先级的映射关系
        Map<Integer, Integer> sortPriority = new HashMap<>();
        sortPriority.put(5, 1);
        sortPriority.put(3, 2);
        sortPriority.put(2, 3);
        sortPriority.put(1, 4);
        sortPriority.put(4, 5);

        return applyItemList.stream()
                .sorted(Comparator.comparingInt(item ->
                        // 未定义的状态默认排最后（优先级6）
                        sortPriority.getOrDefault(item.getApprovalStatus(), 6)
                ))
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
    private Integer calculateWaitingCount(List<GeRenShDTO.ApplyItem> applyItemList) {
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
    private Integer calculateRejectedCount(List<GeRenShDTO.ApplyItem> applyItemList) {
        if (applyItemList == null || applyItemList.isEmpty()) {
            return 0;
        }

        // 传统循环统计状态为3的记录数，与待审批统计逻辑保持一致
        int rejectedCount = 0;
        for (GeRenShDTO.ApplyItem item : applyItemList) {
            // 空值安全判断，避免approvalStatus为null导致空指针
            if (item.getApprovalStatus() != null && item.getApprovalStatus() == 5) {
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
            renewItem.setApplicationId(applicationId);
            renewItem.setIpType(ipType);
            renewItem.setPropertyName(propertyName);
            renewItem.setRenewStatus(agencyState); // renewStatus直接对应agency_state/copyright_state

            // 4. 处理续费截止日期（renewDeadline）
            String renewDeadline = calculateRenewDeadline(applicationId, agencyState);
            renewItem.setRenewDeadline(renewDeadline);

            renewItemList.add(renewItem);
        }

        // 5. 按renewStatus自定义顺序排序：2 → 1 → 3
        // 定义排序优先级映射
        Map<Integer, Integer> sortPriority = new HashMap<>();
        sortPriority.put(2, 1);  // 2排第1位
        sortPriority.put(1, 2);  // 1排第2位
        sortPriority.put(3, 3);  // 3排第3位

        return renewItemList.stream()
                .sorted(Comparator.comparingInt(item ->
                        // 未定义的状态默认排最后（优先级4），避免空指针
                        sortPriority.getOrDefault(item.getRenewStatus(), 4)
                ))
                .collect(Collectors.toList());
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

    @Override
    public Resp<List<CoreStatsDTO.PendingPatentDTO>>getPendingPatents(Integer userId) {
        // 1. 构建返回结果
        List<CoreStatsDTO.PendingPatentDTO> pendingList = new ArrayList<>();

        // 2. 空值安全处理：userId为null直接返回空结果
        if (userId == null) {
            return Resp.success(pendingList);
        }

        // 3. 查询该管理员（userId）管理的所有部门ID（复用calculateIsAdmin的查询逻辑）
        List<Object> manageDeptIdList = getManageDeptIdList(userId);
        // 无管理部门，返回空列表
        if (manageDeptIdList == null || manageDeptIdList.isEmpty()) {
            return Resp.success(pendingList);
        }

        // 4. 筛选ip_application_submit表中：apply_dept_id在管理部门列表中 且 current_step=2的记录
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.in("apply_dept_id", manageDeptIdList)
                .eq("current_step", 2);
        List<IpApplicationSubmit> submitList = ipApplicationSubmitMapper.selectList(submitWrapper);

        // 5. 遍历封装PendingPatentDTO
        for (IpApplicationSubmit submit : submitList) {
            CoreStatsDTO.PendingPatentDTO pendingDTO = new CoreStatsDTO.PendingPatentDTO();

            // 5.1 产权ID（application_id 转为Integer）
            if (submit.getApplicationId() != null) {
                pendingDTO.setId(submit.getApplicationId().intValue());
            } else {
                pendingDTO.setId(0);
            }

            // 5.2 专利名称（取自ip_application_submit的ip_name）
            pendingDTO.setPatentName(submit.getIpName() == null ? "未知名称" : submit.getIpName());

            // 5.3 申请人姓名（关联sys_user表，根据applicant_id查询realName）
            Long applicantId = submit.getApplicantId();
            String applicantName = "未知员工";
            if (applicantId != null) {
                SysUser user = sysUserMapper.selectById(applicantId);
                if (user != null && user.getRealName() != null) {
                    applicantName = user.getRealName();
                }
            }
            pendingDTO.setApplicant(applicantName);

            // 5.4 申请时间（格式化为yyyy-MM-dd，处理空值）
            LocalDateTime applyTime = submit.getApplyTime();
            String applyTimeStr = applyTime != null
                    ? applyTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                    : "未知时间";
            pendingDTO.setApplyTime(applyTimeStr);

            // 5.5 状态固定为“待审核”
            pendingDTO.setStatus("待审核");

            // 5.6 添加到列表
            pendingList.add(pendingDTO);
        }

        // 7. 返回成功响应
        return Resp.success(pendingList);
    }
    /**
     * 工具方法：查询用户（管理员）管理的所有部门ID
     * 逻辑：查询sys_dept表中leader_id = userId的所有dept_id
     * @param userId 管理员用户ID
     * @return 管理部门ID列表
     */
    private List<Object> getManageDeptIdList(Integer userId) {
        QueryWrapper<SysDept> wrapper = new QueryWrapper<>();
        wrapper.eq("leader_id", userId)
                .select("dept_id"); // 仅查询dept_id，提升查询性能
        return sysDeptMapper.selectObjs(wrapper);
    }

    @Override
    public Resp<Boolean> handleCancelApplication(Integer applicationId) {
        // 1. 空值安全处理：applicationId为null直接返回失败
        if (applicationId == null) {
            return Resp.error(HttpStatus.QUERY_ERROR);
        }

        try {
            // 2. 根据applicationId查询ip_application_submit表的记录
            IpApplicationSubmit submit = ipApplicationSubmitMapper.selectById(applicationId);
            // 3. 校验记录是否存在
            if (submit == null) {
                return Resp.error(HttpStatus.UPDATE_ERROR);
            }

            // 4. 校验current_step是否为5（仅已驳回状态可撤销）
            Integer currentStep = submit.getCurrentStep();
            if (currentStep == null || currentStep != 5) {
                return Resp.error(HttpStatus.BAD_REQUEST);
            }

            // 5. 执行删除操作（仅状态5时删除）
            int deleteCount = ipApplicationSubmitMapper.deleteById(applicationId);

            // 6. 判断删除结果并返回响应
            if (deleteCount > 0) {
                return Resp.success(true);
            } else {
                return Resp.error(HttpStatus.FORBIDDEN);
            }
        } catch (Exception e) {
            return Resp.error(HttpStatus.ERROR);
        }
    }
}
