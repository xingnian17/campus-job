package com.campusjob.controller;

import com.campusjob.common.Result;
import com.campusjob.dto.ChangePasswordDTO;
import com.campusjob.dto.ProfileUpdateDTO;
import com.campusjob.service.UserService;
import com.campusjob.vo.ProfileVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public Result<ProfileVO> profile() {
        return Result.success(userService.profile());
    }

    @PutMapping("/profile")
    public Result<Void> update(@RequestBody ProfileUpdateDTO dto) {
        userService.updateProfile(dto);
        return Result.success("保存成功", null);
    }

    @PutMapping("/password")
    public Result<Void> password(@Valid @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(dto);
        return Result.success("密码修改成功", null);
    }
}