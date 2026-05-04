package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.SafetyEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SafetyEventMapper extends BaseMapper<SafetyEvent> {

    @Select("SELECT * FROM safety_event WHERE vessel_id = #{vesselId} ORDER BY reported_at DESC")
    List<SafetyEvent> findByVesselId(Long vesselId);

    @Select("SELECT * FROM safety_event WHERE voyage_id = #{voyageId} ORDER BY reported_at DESC")
    List<SafetyEvent> findByVoyageId(Long voyageId);

    @Select("SELECT * FROM safety_event WHERE status != 'CLOSED' ORDER BY reported_at DESC")
    List<SafetyEvent> findOpenEvents();
}
