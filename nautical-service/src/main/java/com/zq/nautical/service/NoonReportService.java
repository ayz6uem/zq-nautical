package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.dto.NoonReportDTO;
import com.zq.nautical.entity.NoonReport;

import java.util.List;

public interface NoonReportService {

    NoonReport getById(Long id);

    Page<NoonReport> listPage(int page, int size, Long voyageId);

    List<NoonReport> listByVoyageId(Long voyageId);

    NoonReport create(NoonReportDTO dto);

    void validateDailyReport(Long voyageId, java.time.LocalDate reportDate);

    NoonReport getLastReport(Long voyageId);
}
