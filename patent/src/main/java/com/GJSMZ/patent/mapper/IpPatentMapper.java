package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.IpPatent;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface IpPatentMapper extends BaseMapper<IpPatent> {

    @Update("UPDATE ip_patent SET annual_fee_amount = #{amount}, update_time = NOW() WHERE application_id = #{applicationId}")
    int updateAnnualFeeAmountByApplicationId(@Param("applicationId") Long applicationId, @Param("amount") BigDecimal amount);
}
