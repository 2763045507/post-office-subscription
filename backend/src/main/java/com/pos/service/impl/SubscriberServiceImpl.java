package com.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.entity.Subscriber;
import com.pos.mapper.SubscriberMapper;
import com.pos.service.SubscriberService;
import org.springframework.stereotype.Service;

@Service
public class SubscriberServiceImpl extends ServiceImpl<SubscriberMapper, Subscriber> implements SubscriberService {
}
