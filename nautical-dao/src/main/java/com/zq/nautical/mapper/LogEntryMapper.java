package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.LogEntry;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface LogEntryMapper extends BaseMapper<LogEntry> {

    @Select("SELECT * FROM log_entry WHERE voyage_id = #{voyageId} ORDER BY entry_date DESC, entry_time DESC")
    List<LogEntry> findByVoyageId(Long voyageId);

    @Select("SELECT * FROM log_entry WHERE vessel_id = #{vesselId} ORDER BY entry_date DESC, entry_time DESC LIMIT 1")
    LogEntry findLastByVesselId(Long vesselId);

    @Select("SELECT * FROM log_entry WHERE voyage_id = #{voyageId} ORDER BY entry_date DESC, entry_time DESC LIMIT 1")
    LogEntry findLastByVoyageId(Long voyageId);

    @Select("SELECT * FROM log_entry WHERE vessel_id = #{vesselId} AND entry_date >= #{startDate} ORDER BY entry_date, entry_time")
    List<LogEntry> findByVesselIdAndDateRange(Long vesselId, LocalDateTime startDate);
}
