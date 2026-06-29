package com.example.Kcsj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.Kcsj.entity.Assess;
import org.apache.ibatis.annotations.Select;

public interface AssessMapper extends BaseMapper<Assess> {

    @Select("select * from assess where username = #{username}")
    Assess selectByUsername(String username);
}
