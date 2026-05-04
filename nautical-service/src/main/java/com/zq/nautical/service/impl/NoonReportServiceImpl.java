package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.common.util.DateUtils;
import com.zq.nautical.common.util.PositionUtils;
import com.zq.nautical.dto.NoonReportDTO;
import com.zq.nautical.entity.NoonReport;
import com.zq.nautical.mapper.NoonReportMapper;
import com.zq.nautical.service.NoonReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoonReportServiceImpl implements NoonReportService {

    private final NoonReportMapper noonReportMapper;

    @Override
    public NoonReport getById(Long id) {
        NoonReport report = noonReportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return report;
    }

    @Override
    public Page<NoonReport> listPage(int page, int size, Long voyageId) {
        Page<NoonReport> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<NoonReport> wrapper = new LambdaQueryWrapper<>();
        if (voyageId != null) {
            wrapper.eq(NoonReport::getVoyageId, voyageId);
        }
        wrapper.orderByDesc(NoonReport::getReportDate);
        return noonReportMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<NoonReport> listByVoyageId(Long voyageId) {
        return noonReportMapper.findByVoyageId(voyageId);
    }

    @Override
    @Transactional
    public NoonReport create(NoonReportDTO dto) {
        validateDailyReport(dto.getVoyageId(), dto.getReportDate());
        
        NoonReport report = new NoonReport();
        report.setVoyageId(dto.getVoyageId());
        report.setReportDate(dto.getReportDate());
        
        if (dto.getLatitudeStr() != null && dto.getLongitudeStr() != null) {
            report.setPosition(PositionUtils.createPositionJson(dto.getLatitudeStr(), dto.getLongitudeStr()));
        }
        
        report.setCourse(dto.getCourse());
        report.setSpeed(dto.getSpeed());
        report.setDistanceMadeGood(dto.getDistanceMadeGood());
        report.setDistanceToGo(dto.getDistanceToGo());
        report.setFuelConsumed(dto.getFuelConsumed());
        report.setFuelRemaining(dto.getFuelRemaining());
        report.setCargoStatus(dto.getCargoStatus());
        report.setWeatherSummary(dto.getWeatherSummary());
        report.setEta(dto.getEta());
        report.setRemarks(dto.getRemarks());
        
        noonReportMapper.insert(report);
        return report;
    }

    @Override
    public void validateDailyReport(Long voyageId, LocalDate reportDate) {
        NoonReport existing = noonReportMapper.findByVoyageIdAndDate(voyageId, reportDate);
        if (existing != null) {
            throw new BusinessException(ErrorCode.NOON_REPORT_DAILY_ERROR);
        }
    }

    @Override
    public NoonReport getLastReport(Long voyageId) {
        return noonReportMapper.findLastByVoyageId(voyageId);
    }
}
