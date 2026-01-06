package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.IpTrademark;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface IpTrademarkMapper extends BaseMapper<IpTrademark> {

    @Update("UPDATE ip_trademark SET annual_fee_amount = #{amount}, update_time = NOW() WHERE application_id = #{applicationId}")
    int updateAnnualFeeAmountByApplicationId(@Param("applicationId") Long applicationId, @Param("amount") BigDecimal amount);
}
