package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.NoonReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface NoonReportMapper extends BaseMapper<NoonReport> {

    @Select("SELECT * FROM noon_report WHERE voyage_id = #{voyageId} ORDER BY report_date DESC")
    List<NoonReport> findByVoyageId(Long voyageId);

    @Select("SELECT * FROM noon_report WHERE voyage_id = #{voyageId} AND report_date = #{reportDate}")
    NoonReport findByVoyageIdAndDate(Long voyageId, LocalDate reportDate);

    @Select("SELECT * FROM noon_report WHERE voyage_id = #{voyageId} ORDER BY report_date DESC LIMIT 1")
    NoonReport findLastByVoyageId(Long voyageId);
}
