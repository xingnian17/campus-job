package com.campusjob.controller;

import com.campusjob.common.PageResult;
import com.campusjob.common.Result;
import com.campusjob.dto.AuditDTO;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.SysNotice;
import com.campusjob.entity.SysUser;
import com.campusjob.service.AdminService;
import com.campusjob.service.NoticeService;
import com.campusjob.vo.JobVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final NoticeService noticeService;

    @GetMapping("/enterprise/page")
    public Result<PageResult<EnterpriseInfo>> enterprisePage(@RequestParam(defaultValue = "1") long current,
                                                             @RequestParam(defaultValue = "10") long size,
                                                             @RequestParam(required = false) String keyword,
                                                             @RequestParam(required = false) Integer auditStatus) {
        return Result.success(adminService.enterprisePage(current, size, keyword, auditStatus));
    }

    @PutMapping("/enterprise/{id}/audit")
    public Result<Void> auditEnterprise(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        adminService.auditEnterprise(id, dto);
        return Result.success("审核结果已保存", null);
    }

    @GetMapping("/job/page")
    public Result<PageResult<JobVO>> jobPage(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Integer auditStatus) {
        return Result.success(adminService.jobPage(current, size, keyword, auditStatus));
    }

    @PutMapping("/job/{id}/audit")
    public Result<Void> auditJob(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        adminService.auditJob(id, dto);
        return Result.success("审核结果已保存", null);
    }

    @GetMapping("/user/page")
    public Result<PageResult<SysUser>> userPage(@RequestParam(defaultValue = "1") long current,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Integer role,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Integer status) {
        return Result.success(adminService.userPage(current, size, role, keyword, status));
    }

    @PutMapping("/user/{id}/status")
    public Result<Void> userStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateUserStatus(id, status);
        return Result.success(status == 1 ? "账号已启用" : "账号已禁用", null);
    }

    @PostMapping("/notice")
    public Result<Void> createNotice(@RequestBody SysNotice notice) {
        noticeService.create(notice);
        return Result.success("公告已保存", null);
    }

    @PutMapping("/notice/{id}")
    public Result<Void> updateNotice(@PathVariable Long id, @RequestBody SysNotice notice) {
        noticeService.update(id, notice);
        return Result.success("公告已更新", null);
    }

    @DeleteMapping("/notice/{id}")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success("公告已删除", null);
    }
}