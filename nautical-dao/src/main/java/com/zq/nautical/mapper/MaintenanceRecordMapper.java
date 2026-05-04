package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.MaintenanceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MaintenanceRecordMapper extends BaseMapper<MaintenanceRecord> {

    @Select("SELECT * FROM maintenance_record WHERE vessel_id = #{vesselId} ORDER BY started_at DESC")
    List<MaintenanceRecord> findByVesselId(Long vesselId);

    @Select("SELECT * FROM maintenance_record WHERE status != 'COMPLETED' ORDER BY started_at")
    List<MaintenanceRecord> findOpenRecords();
}
