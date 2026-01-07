package com.GJSMZ.patent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.*;
import com.GJSMZ.patent.mapper.*;
import com.GJSMZ.patent.service.IpApplicationSubmitService;
import com.GJSMZ.patent.dto.IpDetailVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 知识产权申请业务实现类
 */
@Service
public class IpApplicationSubmitServiceImpl extends ServiceImpl<IpApplicationSubmitMapper, IpApplicationSubmit> implements IpApplicationSubmitService {

    @Autowired
    private IpPatentMapper ipPatentMapper;
    @Autowired
    private IpTrademarkMapper ipTrademarkMapper;
    @Autowired
    private IpCopyrightMapper ipCopyrightMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysDeptMapper sysDeptMapper;
    @Autowired
    private IpDocumentMapper ipDocumentMapper;

    @Override
    public Page<IpApplicationSubmit> getIpList(Long deptId, Integer ipType, Integer page, Integer size) {
        // 1. 构建分页对象
        Page<IpApplicationSubmit> pageObj = new Page<>(page, size);

        // 2. 构建查询条件
        LambdaQueryWrapper<IpApplicationSubmit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IpApplicationSubmit::getApplyDeptId, deptId);
        // 筛选类型（0=全部）
        if (ipType != null && ipType > 0) {
            wrapper.eq(IpApplicationSubmit::getIpType, ipType);
        }
        // 按申请时间倒序
        wrapper.orderByDesc(IpApplicationSubmit::getApplyTime);

        // 3. 分页查询
        return this.page(pageObj, wrapper);
    }

    @Override
    public IpDetailVO getIpDetail(Long applicationId) {
        // 1. 查主表
        IpApplicationSubmit submit = this.getById(applicationId);
        if (submit == null) return null;

        IpDetailVO vo = new IpDetailVO();
        BeanUtils.copyProperties(submit, vo);

        // 2. 查人名、部门名
        if (submit.getApplicantId() != null) {
            SysUser user = sysUserMapper.selectById(submit.getApplicantId());
            if (user != null) vo.setApplicantName(user.getRealName());
        }
        if (submit.getApplyDeptId() != null) {
            SysDept dept = sysDeptMapper.selectById(submit.getApplyDeptId());
            if (dept != null) vo.setDeptName(dept.getDeptName());
        }

        // 3. 根据类型查子表
        Integer type = submit.getIpType();
        if (type == 1) { // Patent
            IpPatent patent = ipPatentMapper.selectById(applicationId);
            if (patent != null) {
                BeanUtils.copyProperties(patent, vo);
                // 处理类型不一致的字段，如 expireDate
                if (patent.getExpireDate() != null) {
                     vo.setExpireDate(patent.getExpireDate());
                }
            }
        } else if (type == 2) { // Trademark
            IpTrademark trademark = ipTrademarkMapper.selectById(applicationId);
            if (trademark != null) {
                BeanUtils.copyProperties(trademark, vo);
                if (trademark.getExpireDate() != null) {
                    // LocalDate -> Date
                    vo.setExpireDate(java.sql.Date.valueOf(trademark.getExpireDate()));
                }
            }
        } else if (type == 3) { // Copyright
            IpCopyright copyright = ipCopyrightMapper.selectById(applicationId);
            if (copyright != null) {
                BeanUtils.copyProperties(copyright, vo);
                if (copyright.getExpireDate() != null) {
                    vo.setExpireDate(java.sql.Date.valueOf(copyright.getExpireDate()));
                }
            }
        }

        // 4. 查相关文档
        QueryWrapper<IpDocument> docQw = new QueryWrapper<>();
        docQw.eq("ip_id", applicationId);
        vo.setDocuments(ipDocumentMapper.selectList(docQw));

        return vo;
    }
}