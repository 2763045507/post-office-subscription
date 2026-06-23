package com.pos.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.pos.entity.Publication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PublicationMapper extends BaseMapper<Publication> {

    /**
     * 分页查询出版物（含出版社名称）
     */
    IPage<Publication> selectPageWithPublisher(IPage<Publication> page, @Param(Constants.WRAPPER) Wrapper<Publication> wrapper);
}
