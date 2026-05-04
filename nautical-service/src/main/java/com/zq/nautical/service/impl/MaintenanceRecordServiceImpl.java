package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.common.util.DateUtils;
import com.zq.nautical.entity.MaintenanceRecord;
import com.zq.nautical.entity.enums.MaintenanceStatus;
import com.zq.nautical.mapper.MaintenanceRecordMapper;
import com.zq.nautical.service.MaintenanceRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceRecordServiceImpl implements MaintenanceRecordService {

    private final MaintenanceRecordMapper maintenanceRecordMapper;

    @Override
    public MaintenanceRecord getById(Long id) {
        MaintenanceRecord record = maintenanceRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return record;
    }

    @Override
    public Page<MaintenanceRecord> listPage(int page, int size, Long vesselId) {
        Page<MaintenanceRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<MaintenanceRecord> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(MaintenanceRecord::getVesselId, vesselId);
        }
        wrapper.orderByDesc(MaintenanceRecord::getStartedAt);
        return maintenanceRecordMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<MaintenanceRecord> listByVesselId(Long vesselId) {
        return maintenanceRecordMapper.findByVesselId(vesselId);
    }

    @Override
    public List<MaintenanceRecord> listOpenRecords() {
        return maintenanceRecordMapper.findOpenRecords();
    }

    @Override
    @Transactional
    public MaintenanceRecord create(MaintenanceRecord record) {
        record.setStartedAt(record.getStartedAt() != null ? record.getStartedAt() : DateUtils.nowUtc());
        record.setStatus(record.getStatus() != null ? record.getStatus() : MaintenanceStatus.OPEN);
        maintenanceRecordMapper.insert(record);
        return record;
    }

    @Override
    @Transactional
    public MaintenanceRecord complete(Long id, LocalDateTime completedAt) {
        MaintenanceRecord record = getById(id);
        if (record.getStatus() == MaintenanceStatus.COMPLETED) {
            throw new BusinessException("该维护记录已完成");
        }
        record.setCompletedAt(completedAt != null ? completedAt : DateUtils.nowUtc());
        record.setStatus(MaintenanceStatus.COMPLETED);
        maintenanceRecordMapper.updateById(record);
        return record;
    }
}
