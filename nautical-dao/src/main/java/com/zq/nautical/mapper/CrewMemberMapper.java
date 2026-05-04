package com.zq.nautical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.nautical.entity.CrewMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CrewMemberMapper extends BaseMapper<CrewMember> {

    @Select("SELECT * FROM crew_member WHERE vessel_id = #{vesselId} ORDER BY rank")
    List<CrewMember> findByVesselId(Long vesselId);

    @Select("SELECT * FROM crew_member WHERE certificate_expiry BETWEEN #{startDate} AND #{endDate}")
    List<CrewMember> findCertificateExpiringBetween(LocalDate startDate, LocalDate endDate);
}
