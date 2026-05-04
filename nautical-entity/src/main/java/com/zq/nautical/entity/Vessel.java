package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.nautical.entity.enums.VesselStatus;
import com.zq.nautical.entity.enums.VesselType;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("vessel")
public class Vessel {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private String imoNumber;

    private String mmsi;

    private VesselType vesselType;

    private String flag;

    private BigDecimal grossTonnage;

    private BigDecimal netTonnage;

    private BigDecimal lengthOverall;

    private BigDecimal beam;

    private BigDecimal draft;

    private Integer yearBuilt;

    private String classificationSociety;

    private VesselStatus status;
}
