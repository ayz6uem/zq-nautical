package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CrewRank {

    CAPTAIN("CAPTAIN", "船长"),
    CHIEF_OFFICER("CHIEF_OFFICER", "大副"),
    SECOND_OFFICER("SECOND_OFFICER", "二副"),
    THIRD_OFFICER("THIRD_OFFICER", "三副"),
    CHIEF_ENGINEER("CHIEF_ENGINEER", "轮机长"),
    SECOND_ENGINEER("SECOND_ENGINEER", "二管轮"),
    BOSUN("BOSUN", "水手长"),
    ABLE_SEAMAN("ABLE_SEAMAN", "一级水手"),
    ORDINARY_SEAMAN("ORDINARY_SEAMAN", "普通水手"),
    COOK("COOK", "厨师"),
    CADET("CADET", "实习生");

    @EnumValue
    private final String code;
    private final String name;

    CrewRank(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
