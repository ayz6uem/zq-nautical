package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.entity.CrewMember;
import com.zq.nautical.entity.enums.CrewStatus;

import java.util.List;

public interface CrewMemberService {

    CrewMember getById(Long id);

    Page<CrewMember> listPage(int page, int size, Long vesselId, CrewStatus status);

    List<CrewMember> listByVesselId(Long vesselId);

    List<CrewMember> listCertificateExpiring();

    CrewMember create(CrewMember crew);

    CrewMember update(CrewMember crew);

    void delete(Long id);

    boolean isCertificateExpiring(CrewMember crew);
}
