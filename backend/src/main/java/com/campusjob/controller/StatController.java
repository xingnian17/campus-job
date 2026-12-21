package com.campusjob.controller;

import com.campusjob.common.Result;
import com.campusjob.service.StatService;
import com.campusjob.vo.DashboardVO;
import com.campusjob.vo.StatOverviewVO;
import com.campusjob.vo.TrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stat")
@RequiredArgsConstructor
public class StatController {

    private final StatService statService;

    @GetMapping("/overview")
    public Result<StatOverviewVO> overview() {
        return Result.success(statService.overview());
    }

    @GetMapping("/trend")
    public Result<TrendVO> trend() {
        return Result.success(statService.trend());
    }

    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard() {
        return Result.success(statService.dashboard());
    }
}