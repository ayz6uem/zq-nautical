package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.PortCall;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PortCallMapper extends BaseMapper<PortCall> {

    @Select("SELECT * FROM port_call WHERE voyage_id = #{voyageId} ORDER BY arrival_time")
    List<PortCall> findByVoyageId(Long voyageId);

    @Select("SELECT port_name, COUNT(*) as count FROM port_call GROUP BY port_name ORDER BY count DESC")
    java.util.List<java.util.Map<String, Object>> findPortCallFrequency();
}
