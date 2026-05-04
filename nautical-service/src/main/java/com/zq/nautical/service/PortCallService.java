package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.dto.PortCallDTO;
import com.zq.nautical.entity.PortCall;

import java.util.List;

public interface PortCallService {

    PortCall getById(Long id);

    Page<PortCall> listPage(int page, int size, Long voyageId);

    List<PortCall> listByVoyageId(Long voyageId);

    PortCall create(PortCallDTO dto);

    PortCall recordDeparture(Long id, java.time.LocalDateTime departureTime);
}
