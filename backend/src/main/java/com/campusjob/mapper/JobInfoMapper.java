package com.campusjob.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusjob.entity.JobInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobInfoMapper extends BaseMapper<JobInfo> {
}