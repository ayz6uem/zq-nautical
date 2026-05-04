package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.dto.VoyageDTO;
import com.zq.nautical.entity.Voyage;
import com.zq.nautical.entity.enums.VoyageStatus;

import java.util.List;

public interface VoyageService {

    Voyage getById(Long id);

    Page<Voyage> listPage(int page, int size, Long vesselId, VoyageStatus status);

    List<Voyage> listByVesselId(Long vesselId);

    List<Voyage> listActiveVoyages();

    Voyage create(VoyageDTO dto);

    Voyage updateStatus(Long id, VoyageStatus status);

    void cancel(Long id);

    String getVesselTrack(Long vesselId);
}
