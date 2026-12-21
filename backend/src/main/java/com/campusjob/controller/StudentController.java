package com.campusjob.controller;

import com.campusjob.common.Result;
import com.campusjob.entity.StudentInfo;
import com.campusjob.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/resume")
    public Result<StudentInfo> resume() {
        return Result.success(studentService.getResume());
    }

    @PutMapping("/resume")
    public Result<Void> saveResume(@RequestBody StudentInfo form) {
        studentService.saveResume(form);
        return Result.success("简历已保存", null);
    }
}