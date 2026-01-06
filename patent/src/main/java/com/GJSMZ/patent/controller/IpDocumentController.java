package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.entity.IpDocument;
import com.GJSMZ.patent.mapper.*;
import com.GJSMZ.patent.entity.IpPatent;
import com.GJSMZ.patent.entity.IpTrademark;
import com.GJSMZ.patent.entity.IpCopyright;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.GJSMZ.patent.dto.Resp;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.web.bind.annotation.PathVariable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.net.MalformedURLException;

@RestController
@RequestMapping("/api/ip-documents")
/**
 * 文档操作
 * @author zhuyixin
 */
public class IpDocumentController {

    @Autowired
    private IpDocumentMapper ipDocumentMapper;

    @Autowired
    private IpPatentMapper ipPatentMapper;

    @Autowired
    private IpTrademarkMapper ipTrademarkMapper;

    @Autowired
    private IpCopyrightMapper ipCopyrightMapper;

    @Autowired
    private IpApplicationSubmitMapper ipApplicationSubmitMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 搜索功能
     * @param keyword 专利关键词
     * @param code 专利码
     * @return Resp.success(result)
     */
    @GetMapping("/search")
    public Resp<Map<String,Object>> search(@RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "code", required = false) String code) {
        // 1. 根据关键字找匹配的应用ID (通过申请人姓名搜索)
        List<Long> matchedAppIds = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            QueryWrapper<SysUser> userQw = new QueryWrapper<>();
            userQw.like("real_name", keyword.trim());
            List<SysUser> matchedUsers = sysUserMapper.selectList(userQw);
            if (!matchedUsers.isEmpty()) {
                List<Long> userIds = matchedUsers.stream().map(SysUser::getUserId).collect(Collectors.toList());
                QueryWrapper<IpApplicationSubmit> submitQw = new QueryWrapper<>();
                submitQw.in("applicant_id", userIds);
                List<IpApplicationSubmit> submits = ipApplicationSubmitMapper.selectList(submitQw);
                matchedAppIds = submits.stream().map(IpApplicationSubmit::getApplicationId).collect(Collectors.toList());
            }
        }

        // 2. 执行搜索
        // 搜索文档
        QueryWrapper<IpDocument> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            final List<Long> ids = matchedAppIds;
            qw.and(wrapper -> {
                wrapper.like("doc_name", keyword.trim())
                       .or().like("doc_type", keyword.trim())
                       .or().like("doc_url", keyword.trim());
                if (!ids.isEmpty()) {
                    wrapper.or().in("ip_id", ids);
                }
            });
        }
        if (code != null && !code.trim().isEmpty()) {
            qw.eq("ip_id", code.trim());
        }
        List<IpDocument> docs = ipDocumentMapper.selectList(qw);

        // 搜索专利
        QueryWrapper<IpPatent> pw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            final List<Long> ids = matchedAppIds;
            pw.and(w -> {
                w.like("ip_name", keyword.trim()).or().like("publication_number", keyword.trim());
                if (!ids.isEmpty()) {
                    w.or().in("application_id", ids);
                }
            });
        }
        if (code != null && !code.trim().isEmpty()) {
            pw.eq("application_id", code.trim());
        }
        List<IpPatent> patents = ipPatentMapper.selectList(pw);

        // 搜索商标
        QueryWrapper<IpTrademark> tw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            final List<Long> ids = matchedAppIds;
            tw.and(w -> {
                w.like("ip_name", keyword.trim()).or().like("trademark_no", keyword.trim());
                if (!ids.isEmpty()) {
                    w.or().in("application_id", ids);
                }
            });
        }
        if (code != null && !code.trim().isEmpty()) {
            tw.eq("application_id", code.trim());
        }
        List<IpTrademark> trademarks = ipTrademarkMapper.selectList(tw);

        // 搜索著作权
        QueryWrapper<IpCopyright> cw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            final List<Long> ids = matchedAppIds;
            cw.and(w -> {
                w.like("ip_name", keyword.trim());
                if (!ids.isEmpty()) {
                    w.or().in("application_id", ids);
                }
            });
        }
        if (code != null && !code.trim().isEmpty()) {
            cw.eq("application_id", code.trim());
        }
        List<IpCopyright> copyrights = ipCopyrightMapper.selectList(cw);

        // 3. 收集所有结果的 Application ID 并获取其申请人姓名
        Set<Long> allAppIds = new HashSet<>();
        docs.forEach(d -> allAppIds.add((long)d.getIpId()));
        patents.forEach(p -> allAppIds.add(p.getApplicationId()));
        trademarks.forEach(t -> allAppIds.add(t.getApplicationId()));
        copyrights.forEach(c -> allAppIds.add(c.getApplicationId()));

        Map<Long, String> applicantNamesMap = new HashMap<>();
        if (!allAppIds.isEmpty()) {
            List<IpApplicationSubmit> submits = ipApplicationSubmitMapper.selectList(
                    new QueryWrapper<IpApplicationSubmit>().in("application_id", allAppIds)
            );
            if (!submits.isEmpty()) {
                Set<Long> userIds = submits.stream().map(IpApplicationSubmit::getApplicantId).collect(Collectors.toSet());
                List<SysUser> users = sysUserMapper.selectList(new QueryWrapper<SysUser>().in("user_id", userIds));
                Map<Long, String> userMap = users.stream().collect(Collectors.toMap(SysUser::getUserId, SysUser::getRealName));
                for (IpApplicationSubmit s : submits) {
                    if (s.getApplicantId() != null) {
                        applicantNamesMap.put(s.getApplicationId(), userMap.get(s.getApplicantId()));
                    }
                }
            }
        }

        Map<String,Object> result = new HashMap<>();
        result.put("documents", docs);
        result.put("patents", patents);
        result.put("trademarks", trademarks);
        result.put("copyrights", copyrights);
        result.put("applicantNamesMap", applicantNamesMap);

        // 保持兼容性：如果搜索了特定 code，设置 applicantName
        if (code != null && !code.trim().isEmpty()) {
            try {
                result.put("applicantName", applicantNamesMap.get(Long.valueOf(code.trim())));
            } catch (Exception ignored) {}
        }

        return Resp.success(result);
    }

    /**
     * 下载功能
     * @param docId 文档id
     * @return 下载链接
     */
    @GetMapping("/download/{docId}")
    public ResponseEntity<Resource> download(@PathVariable Integer docId) {
        IpDocument doc = ipDocumentMapper.selectById(docId);
        if (doc == null || doc.getDocUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path path = Paths.get(doc.getDocUrl());
            Resource resource = new UrlResource(path.toUri());

            if (resource.exists() || resource.isReadable()) {
                MediaType mediaType = MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM);
                ContentDisposition contentDisposition = ContentDisposition.attachment()
                        .filename(doc.getDocName(), StandardCharsets.UTF_8)
                        .build();
                return ResponseEntity.ok()
                        .contentType(mediaType)
                        .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
