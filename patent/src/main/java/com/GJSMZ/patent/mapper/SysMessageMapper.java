package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.SysMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysMessageMapper extends BaseMapper<SysMessage> {

    @Select("SELECT * FROM sys_message WHERE idem_key = #{idemKey} LIMIT 1")
    SysMessage selectByIdemKey(String idemKey);
}
