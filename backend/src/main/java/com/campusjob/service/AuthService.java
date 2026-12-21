package com.campusjob.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.config.JwtUtil;
import com.campusjob.dto.LoginDTO;
import com.campusjob.dto.RegisterDTO;
import com.campusjob.dto.ResetPasswordDTO;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.StudentInfo;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.StudentInfoMapper;
import com.campusjob.mapper.SysUserMapper;
import com.campusjob.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final StudentInfoMapper studentMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * F01 注册：按角色同时创建账号与学生/企业档案
     */
    @Transactional
    public void register(RegisterDTO dto) {
        if (dto.getRole() == null || dto.getRole() == Const.ROLE_ADMIN) {
            throw new BusinessException("注册角色只能是学生或企业");
        }
        Long exist = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exist > 0) {
            throw new BusinessException("该登录账号已被注册，请更换");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(Const.USER_NORMAL);
        userMapper.insert(user);

        if (dto.getRole() == Const.ROLE_STUDENT) {
            if (!StringUtils.hasText(dto.getRealName()) || !StringUtils.hasText(dto.getStudentNo())) {
                throw new BusinessException("学生注册需填写真实姓名与学号");
            }
            Long noExist = studentMapper.selectCount(new LambdaQueryWrapper<StudentInfo>()
                    .eq(StudentInfo::getStudentNo, dto.getStudentNo()));
            if (noExist > 0) {
                throw new BusinessException("该学号已被注册");
            }
            StudentInfo student = new StudentInfo();
            student.setUserId(user.getId());
            student.setRealName(dto.getRealName());
            student.setStudentNo(dto.getStudentNo());
            student.setCollege(dto.getCollege());
            student.setMajor(dto.getMajor());
            student.setGrade(dto.getGrade());
            studentMapper.insert(student);
        } else {
            if (!StringUtils.hasText(dto.getEntName()) || !StringUtils.hasText(dto.getContactName())
                    || !StringUtils.hasText(dto.getContactPhone())) {
                throw new BusinessException("企业注册需填写企业名称、联系人与联系电话");
            }
            EnterpriseInfo ent = new EnterpriseInfo();
            ent.setUserId(user.getId());
            ent.setEntName(dto.getEntName());
            ent.setContactName(dto.getContactName());
            ent.setContactPhone(dto.getContactPhone());
            ent.setAddress(dto.getAddress());
            ent.setAuditStatus(Const.AUDIT_PENDING);
            enterpriseMapper.insert(ent);
        }
    }

    /**
     * F02 登录：校验密码与账号状态，签发 JWT
     */
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BusinessException("账号不存在，请先注册");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误，请重新输入");
        }
        if (user.getStatus() == null || user.getStatus() == Const.USER_DISABLED) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.createToken(user.getId(), user.getRole(), user.getPassword()));
        vo.setRole(user.getRole());
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setAvatar(user.getAvatar());

        if (user.getRole() == Const.ROLE_STUDENT) {
            StudentInfo student = studentMapper.selectOne(new LambdaQueryWrapper<StudentInfo>()
                    .eq(StudentInfo::getUserId, user.getId()));
            vo.setName(student == null ? user.getUsername() : student.getRealName());
        } else if (user.getRole() == Const.ROLE_ENTERPRISE) {
            EnterpriseInfo ent = enterpriseMapper.selectOne(new LambdaQueryWrapper<EnterpriseInfo>()
                    .eq(EnterpriseInfo::getUserId, user.getId()));
            vo.setName(ent == null ? user.getUsername() : ent.getEntName());
        } else {
            vo.setName("平台管理员");
        }
        return vo;
    }

    /**
     * F03 找回密码：手机号 + 固定验证码 123456
     */
    public void resetPassword(ResetPasswordDTO dto) {
        if (!Const.DEMO_CODE.equals(dto.getCode())) {
            throw new BusinessException("验证码错误，课程演示验证码为 123456");
        }
        if (dto.getNewPassword().length() < 6) {
            throw new BusinessException("新密码至少 6 位");
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, dto.getPhone()).last("limit 1"));
        if (user == null) {
            throw new BusinessException("该手机号未绑定账号");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    public BCryptPasswordEncoder encoder() {
        return passwordEncoder;
    }
}