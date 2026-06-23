package com.pos.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pos.entity.Delivery;
import com.pos.vo.DeliveryVO;

import java.util.List;
import java.util.Map;

public interface DeliveryService extends IService<Delivery> {

    /**
     * 分页查询投递列表
     */
    IPage<DeliveryVO> queryDeliveries(Map<String, Object> params, int page, int size);

    /**
     * 导出投递列表
     */
    List<DeliveryVO> exportDeliveries(Map<String, Object> params);

    /**
     * 更新投递状态
     */
    void updateDeliveryStatus(Long id, String status);
}
