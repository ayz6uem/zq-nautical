package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.entity.Vessel;
import com.zq.nautical.entity.enums.VesselStatus;

import java.util.List;

public interface VesselService {

    Vessel getById(Long id);

    Page<Vessel> listPage(int page, int size, String name, VesselStatus status);

    List<Vessel> listAll();

    Vessel create(Vessel vessel);

    Vessel update(Vessel vessel);

    void delete(Long id);

    Object getCurrentPosition(Long vesselId);
}
