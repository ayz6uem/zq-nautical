package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.Voyage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface VoyageMapper extends BaseMapper<Voyage> {

    @Select("SELECT * FROM voyage WHERE vessel_id = #{vesselId} ORDER BY departure_time DESC")
    List<Voyage> findByVesselId(Long vesselId);

    @Select("SELECT * FROM voyage WHERE status = 'IN_PROGRESS' ORDER BY departure_time")
    List<Voyage> findActiveVoyages();
}
