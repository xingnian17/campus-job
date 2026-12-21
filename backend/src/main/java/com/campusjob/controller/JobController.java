package com.campusjob.controller;

import com.campusjob.common.PageResult;
import com.campusjob.common.Result;
import com.campusjob.entity.JobInfo;
import com.campusjob.service.JobService;
import com.campusjob.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping("/job/page")
    public Result<PageResult<JobVO>> page(@RequestParam(defaultValue = "1") long current,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String category,
                                          @RequestParam(required = false) String salarySort) {
        return Result.success(jobService.page(current, size, keyword, category, salarySort));
    }

    @GetMapping("/job/{id}")
    public Result<JobVO> detail(@PathVariable Long id) {
        return Result.success(jobService.detail(id));
    }

    @PostMapping("/job")
    public Result<Long> create(@RequestBody JobInfo form) {
        return Result.success("岗位已提交，等待平台审核", jobService.create(form));
    }

    @PutMapping("/job/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobInfo form) {
        jobService.update(id, form);
        return Result.success("岗位已修改，重新进入审核", null);
    }

    @PutMapping("/job/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        jobService.updateStatus(id, status);
        return Result.success(status == 1 ? "岗位已上架" : "岗位已关闭", null);
    }

    @GetMapping("/enterprise/job/page")
    public Result<PageResult<JobVO>> enterprisePage(@RequestParam(defaultValue = "1") long current,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) Integer auditStatus) {
        return Result.success(jobService.enterprisePage(current, size, keyword, auditStatus));
    }
}