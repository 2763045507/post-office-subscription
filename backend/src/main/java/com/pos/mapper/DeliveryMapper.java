package com.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pos.entity.Delivery;
import com.pos.vo.DeliveryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DeliveryMapper extends BaseMapper<Delivery> {

    /**
     * 投递列表查询（含关联信息）
     */
    IPage<DeliveryVO> selectDeliveryPage(IPage<DeliveryVO> page, @Param("params") Map<String, Object> params);

    /**
     * 投递列表导出（不分页）
     */
    List<DeliveryVO> selectDeliveryList(@Param("params") Map<String, Object> params);
}
