package com.campusjob.controller;

import com.campusjob.common.Result;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.service.EnterpriseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enterprise")
@RequiredArgsConstructor
public class EnterpriseController {

    private final EnterpriseService enterpriseService;

    @GetMapping("/info")
    public Result<EnterpriseInfo> info() {
        return Result.success(enterpriseService.getInfo());
    }

    @PutMapping("/info")
    public Result<Void> save(@RequestBody EnterpriseInfo form) {
        enterpriseService.saveInfo(form);
        return Result.success("资料已保存，等待平台重新审核", null);
    }
}