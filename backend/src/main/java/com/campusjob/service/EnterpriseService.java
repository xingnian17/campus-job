package com.campusjob.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.UserContext;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.mapper.EnterpriseInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EnterpriseService {

    private final EnterpriseInfoMapper enterpriseMapper;

    public EnterpriseInfo currentEnterprise() {
        EnterpriseInfo ent = enterpriseMapper.selectOne(new LambdaQueryWrapper<EnterpriseInfo>()
                .eq(EnterpriseInfo::getUserId, UserContext.getUserId()));
        if (ent == null) {
            throw new BusinessException("未找到企业档案，请联系管理员");
        }
        return ent;
    }

    public EnterpriseInfo getInfo() {
        return currentEnterprise();
    }

    /**
     * F14 保存企业资料：保存后审核状态回到待审核
     */
    public void saveInfo(EnterpriseInfo form) {
        EnterpriseInfo ent = currentEnterprise();
        ent.setEntName(form.getEntName());
        ent.setContactName(form.getContactName());
        ent.setContactPhone(form.getContactPhone());
        ent.setAddress(form.getAddress());
        ent.setLicenseImg(form.getLicenseImg());
        ent.setIntro(form.getIntro());
        ent.setAuditStatus(Const.AUDIT_PENDING);
        ent.setAuditRemark(null);
        ent.setAuditTime(null);
        ent.setUpdateTime(LocalDateTime.now());
        enterpriseMapper.updateById(ent);
    }
}