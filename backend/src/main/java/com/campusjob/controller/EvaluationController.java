package com.campusjob.controller;

import com.campusjob.common.PageResult;
import com.campusjob.common.Result;
import com.campusjob.dto.EvaluationDTO;
import com.campusjob.service.EvaluationService;
import com.campusjob.vo.EvaluationVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/evaluation")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody EvaluationDTO dto) {
        evaluationService.create(dto);
        return Result.success("评价已提交", null);
    }

    @GetMapping("/page")
    public Result<PageResult<EvaluationVO>> page(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) Long toUserId,
                                                 @RequestParam(required = false) Integer direction) {
        return Result.success(evaluationService.page(current, size, toUserId, direction));
    }
}