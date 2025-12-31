package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.entity.IpDocument;
import com.GJSMZ.patent.mapper.IpDocumentMapper;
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

    @GetMapping("/search")
    public Resp<List<IpDocument>> search(@RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "code", required = false) String code) {
        QueryWrapper<IpDocument> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(wrapper -> wrapper.like("doc_name", keyword.trim())
                                     .or().like("doc_type", keyword.trim())
                                     .or().like("doc_url", keyword.trim()));
        }
        if (code != null && !code.trim().isEmpty()) {
            qw.eq("ip_id", code.trim());
        }
        List<IpDocument> list = ipDocumentMapper.selectList(qw);
        return Resp.success(list);
    }
}
