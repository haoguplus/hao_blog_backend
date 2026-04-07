package com.hao.hao_blog_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hao.hao_blog_backend.model.domain.User;
import org.apache.ibatis.annotations.Mapper;

/**
* @author haogu
* @description 针对表【user(用户)】的数据库操作Mapper
* @createDate 2026-03-27 16:02:08
* @Entity generator.domain.User
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {

}




