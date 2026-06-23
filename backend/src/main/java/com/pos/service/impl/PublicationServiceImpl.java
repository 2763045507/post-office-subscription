package com.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.entity.Publication;
import com.pos.mapper.PublicationMapper;
import com.pos.service.PublicationService;
import org.springframework.stereotype.Service;

@Service
public class PublicationServiceImpl extends ServiceImpl<PublicationMapper, Publication> implements PublicationService {
}
