package com.campusjob.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.UserContext;
import com.campusjob.entity.StudentInfo;
import com.campusjob.mapper.StudentInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentInfoMapper studentMapper;

    /**
     * 取当前登录学生的档案，缺失时抛出明确提示
     */
    public StudentInfo currentStudent() {
        StudentInfo student = studentMapper.selectOne(new LambdaQueryWrapper<StudentInfo>()
                .eq(StudentInfo::getUserId, UserContext.getUserId()));
        if (student == null) {
            throw new BusinessException("未找到学生档案，请联系管理员");
        }
        return student;
    }

    public StudentInfo getResume() {
        return currentStudent();
    }

    /**
     * F06 保存简历：只允许修改简历相关字段
     */
    public void saveResume(StudentInfo form) {
        StudentInfo student = currentStudent();
        student.setSkillTags(form.getSkillTags());
        student.setExpectJob(form.getExpectJob());
        student.setExpectSalary(form.getExpectSalary());
        student.setResume(form.getResume());
        if (form.getCollege() != null) {
            student.setCollege(form.getCollege());
        }
        if (form.getMajor() != null) {
            student.setMajor(form.getMajor());
        }
        if (form.getGrade() != null) {
            student.setGrade(form.getGrade());
        }
        studentMapper.updateById(student);
    }

    public Long studentIdOfCurrentUser() {
        return currentStudent().getId();
    }
}