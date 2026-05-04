package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.nautical.entity.enums.CrewRank;
import com.zq.nautical.entity.enums.CrewStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("crew_member")
public class CrewMember {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long vesselId;

    private String name;

    private CrewRank rank;

    private String certificateNo;

    private LocalDate certificateExpiry;

    private String nationality;

    private String passportNo;

    private LocalDate joinedDate;

    private CrewStatus status;
}
