package com.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.entity.Publisher;
import com.pos.mapper.PublisherMapper;
import com.pos.service.PublisherService;
import org.springframework.stereotype.Service;

@Service
public class PublisherServiceImpl extends ServiceImpl<PublisherMapper, Publisher> implements PublisherService {
}
