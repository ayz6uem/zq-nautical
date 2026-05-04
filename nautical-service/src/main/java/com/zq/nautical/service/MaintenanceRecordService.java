package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.entity.MaintenanceRecord;

import java.util.List;

public interface MaintenanceRecordService {

    MaintenanceRecord getById(Long id);

    Page<MaintenanceRecord> listPage(int page, int size, Long vesselId);

    List<MaintenanceRecord> listByVesselId(Long vesselId);

    List<MaintenanceRecord> listOpenRecords();

    MaintenanceRecord create(MaintenanceRecord record);

    MaintenanceRecord complete(Long id, java.time.LocalDateTime completedAt);
}
