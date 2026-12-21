package com.campusjob.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.UserContext;
import com.campusjob.common.Validators;
import com.campusjob.dto.ChangePasswordDTO;
import com.campusjob.dto.ProfileUpdateDTO;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.StudentInfo;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.StudentInfoMapper;
import com.campusjob.mapper.SysUserMapper;
import com.campusjob.vo.ProfileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final StudentInfoMapper studentMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SysUser currentUser() {
        SysUser user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new BusinessException("登录信息已失效，请重新登录");
        }
        return user;
    }

    public ProfileVO profile() {
        SysUser user = currentUser();
        ProfileVO vo = new ProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());

        if (user.getRole() == Const.ROLE_STUDENT) {
            vo.setStudentInfo(studentMapper.selectOne(new LambdaQueryWrapper<StudentInfo>()
                    .eq(StudentInfo::getUserId, user.getId())));
        } else if (user.getRole() == Const.ROLE_ENTERPRISE) {
            vo.setEnterpriseInfo(enterpriseMapper.selectOne(new LambdaQueryWrapper<EnterpriseInfo>()
                    .eq(EnterpriseInfo::getUserId, user.getId())));
        }
        return vo;
    }

    public void updateProfile(ProfileUpdateDTO dto) {
        SysUser user = currentUser();
        if (StringUtils.hasText(dto.getPhone())) {
            String phone = dto.getPhone().trim();
            if (!Validators.isPhone(phone)) {
                throw new BusinessException("手机号格式不正确，请填写 11 位手机号");
            }
            Long duplicated = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getPhone, phone)
                    .ne(SysUser::getId, user.getId()));
            if (duplicated > 0) {
                throw new BusinessException("该手机号已被其他账号使用");
            }
            user.setPhone(phone);
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        userMapper.updateById(user);
    }

    public void changePassword(ChangePasswordDTO dto) {
        SysUser user = currentUser();
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (!Validators.isPasswordLengthOk(dto.getNewPassword())) {
            throw new BusinessException("新密码至少 6 位");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        // 密码密文变化后，旧令牌里的指纹不再匹配，改密码即强制重新登录
        userMapper.updateById(user);
    }
}