package com.jobhunter.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobhunter.entity.JobDescription;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobDescriptionMapper extends BaseMapper<JobDescription> {
}
