package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.entity.IpDocument;
import com.GJSMZ.patent.mapper.IpDocumentMapper;
import com.GJSMZ.patent.mapper.IpPatentMapper;
import com.GJSMZ.patent.mapper.IpTrademarkMapper;
import com.GJSMZ.patent.mapper.IpCopyrightMapper;
import com.GJSMZ.patent.entity.IpPatent;
import com.GJSMZ.patent.entity.IpTrademark;
import com.GJSMZ.patent.entity.IpCopyright;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.GJSMZ.patent.dto.Resp;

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

    @GetMapping("/search")
    public Resp<Map<String,Object>> search(@RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "code", required = false) String code) {
        // 搜索文档
        QueryWrapper<IpDocument> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(wrapper -> wrapper.like("doc_name", keyword.trim())
                                     .or().like("doc_type", keyword.trim())
                                     .or().like("doc_url", keyword.trim()));
        }
        if (code != null && !code.trim().isEmpty()) {
            qw.eq("ip_id", code.trim());
        }
        List<IpDocument> docs = ipDocumentMapper.selectList(qw);

        // 搜索专利
        QueryWrapper<IpPatent> pw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            pw.and(w -> w.like("ip_name", keyword.trim()).or().like("publication_number", keyword.trim()));
        }
        if (code != null && !code.trim().isEmpty()) {
            pw.eq("application_id", code.trim());
        }
        List<IpPatent> patents = ipPatentMapper.selectList(pw);

        // 搜索商标
        QueryWrapper<IpTrademark> tw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            tw.and(w -> w.like("ip_name", keyword.trim()).or().like("trademark_no", keyword.trim()));
        }
        if (code != null && !code.trim().isEmpty()) {
            tw.eq("application_id", code.trim());
        }
        List<IpTrademark> trademarks = ipTrademarkMapper.selectList(tw);

        // 搜索著作权
        QueryWrapper<IpCopyright> cw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            cw.and(w -> w.like("ip_name", keyword.trim()));
        }
        if (code != null && !code.trim().isEmpty()) {
            cw.eq("application_id", code.trim());
        }
        List<IpCopyright> copyrights = ipCopyrightMapper.selectList(cw);

        Map<String,Object> result = new HashMap<>();
        result.put("documents", docs);
        result.put("patents", patents);
        result.put("trademarks", trademarks);
        result.put("copyrights", copyrights);
        return Resp.success(result);
    }
}
