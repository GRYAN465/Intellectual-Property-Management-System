package com.GJSMZ.patent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysDept;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.IpApplicationSubmitService;
import com.GJSMZ.patent.service.SysDeptService;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.util.PageInfo;
import com.GJSMZ.patent.util.Result;
import com.GJSMZ.patent.dto.IpApplicationSubmitVO;
import com.GJSMZ.patent.dto.IpDetailVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 知识产权接口控制器
 */
@RestController
@RequestMapping("/api/ip")
public class IpController {

    @Autowired
    private IpApplicationSubmitService ipApplicationSubmitService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysDeptService sysDeptService;

    /**
     * 获取知识产权详情
     */
    @GetMapping("/detail/{id}")
    public Result<IpDetailVO> getIpDetail(@PathVariable Long id) {
        IpDetailVO vo = ipApplicationSubmitService.getIpDetail(id);
        return Result.success(vo);
    }

    /**
     * 分页查询知识产权列表
     * @param deptId 部门ID
     * @param ipType 类型：0-全部 1-专利 2-商标 3-著作权
     * @param page 页码
     * @param size 每页条数
     */
    @GetMapping("/list")
    public Result<PageInfo<IpApplicationSubmitVO>> getIpList(
            @RequestParam Long deptId,
            @RequestParam Integer ipType,
            @RequestParam Integer page,
            @RequestParam Integer size) {

        // 1. 分页查询原始数据
        Page<IpApplicationSubmit> pageResult = ipApplicationSubmitService.getIpList(deptId, ipType, page, size);

        // 2. 转换为VO（补充申请人/部门名称）
        List<IpApplicationSubmitVO> voList = pageResult.getRecords().stream().map(item -> {
            IpApplicationSubmitVO vo = new IpApplicationSubmitVO();
            BeanUtils.copyProperties(item, vo);

            // 补充申请人姓名
            if (item.getApplicantId() != null) {
                SysUser user = sysUserService.getById(item.getApplicantId());
                if (user != null) {
                    vo.setApplicantName(user.getRealName());
                } else {
                    vo.setApplicantName("未知申请人"); // 兜底值
                }
            }

            // 补充部门名称 - 修复：先获取对象，再判空，直接调用getter
            if (item.getApplyDeptId() != null) {
                SysDept dept = sysDeptService.getById(item.getApplyDeptId());
                if (dept != null) {
                    // 直接调用getter方法（Lombok@Data会生成getDeptName()）
                    vo.setDeptName(dept.getDeptName());
                } else {
                    vo.setDeptName("未知部门"); // 兜底值
                }
            }
            return vo;
        }).collect(Collectors.toList());

        // 3. 封装分页结果
        PageInfo<IpApplicationSubmitVO> pageInfo = new PageInfo<>();
        pageInfo.setRecords(voList);
        pageInfo.setTotal(pageResult.getTotal());
        pageInfo.setSize((int) pageResult.getSize());
        pageInfo.setCurrent((int) pageResult.getCurrent());

        return Result.success(pageInfo);
    }
}