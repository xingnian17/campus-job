package com.campusjob.controller;

import com.campusjob.common.PageResult;
import com.campusjob.common.Result;
import com.campusjob.dto.DeliveryHandleDTO;
import com.campusjob.service.DeliveryService;
import com.campusjob.vo.DeliveryVO;
import jakarta.validation.Valid;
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
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public Result<Void> apply(@RequestParam Long jobId,
                              @RequestParam(required = false) String applyRemark) {
        deliveryService.apply(jobId, applyRemark);
        return Result.success("投递成功，请留意消息通知", null);
    }

    @GetMapping("/my")
    public Result<PageResult<DeliveryVO>> my(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) Integer status) {
        return Result.success(deliveryService.myPage(current, size, status));
    }

    @GetMapping("/received")
    public Result<PageResult<DeliveryVO>> received(@RequestParam(defaultValue = "1") long current,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) Integer status,
                                                   @RequestParam(required = false) String keyword) {
        return Result.success(deliveryService.receivedPage(current, size, status, keyword));
    }

    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @Valid @RequestBody DeliveryHandleDTO dto) {
        deliveryService.handle(id, dto);
        return Result.success("处理成功", null);
    }
}