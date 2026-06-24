package com.jobhunter.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobhunter.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
