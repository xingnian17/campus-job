package com.campusjob.controller;

import com.campusjob.common.Result;
import com.campusjob.service.RecommendService;
import com.campusjob.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/job")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    @GetMapping("/recommend")
    public Result<List<JobVO>> recommend(@RequestParam(required = false) Integer limit) {
        return Result.success(recommendService.recommend(limit));
    }
}