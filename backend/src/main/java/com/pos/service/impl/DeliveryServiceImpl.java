package com.pos.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.entity.Delivery;
import com.pos.mapper.DeliveryMapper;
import com.pos.service.DeliveryService;
import com.pos.vo.DeliveryVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DeliveryServiceImpl extends ServiceImpl<DeliveryMapper, Delivery> implements DeliveryService {

    @Override
    public IPage<DeliveryVO> queryDeliveries(Map<String, Object> params, int page, int size) {
        Page<DeliveryVO> pageParam = new Page<>(page, size);
        return baseMapper.selectDeliveryPage(pageParam, params);
    }

    @Override
    public List<DeliveryVO> exportDeliveries(Map<String, Object> params) {
        return baseMapper.selectDeliveryList(params);
    }

    @Override
    public void updateDeliveryStatus(Long id, String status) {
        Delivery delivery = getById(id);
        if (delivery == null) {
            throw new IllegalArgumentException("投递记录不存在");
        }
        delivery.setStatus(status);
        updateById(delivery);
    }
}
