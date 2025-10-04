package com.itheima.ai.dao;

import lombok.extern.slf4j.Slf4j;
import com.itheima.ai.entity.po.School;
import com.itheima.ai.mapper.SchoolMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Repository;

/**
 * 校区表(school)数据DAO
 *
 * @author kancy
 * @since 2025-10-03 20:25:14
 * @description 由 Mybatisplus Code Generator 创建
 */
@Slf4j
@Repository
public class SchoolDao extends ServiceImpl<SchoolMapper, School> {

}