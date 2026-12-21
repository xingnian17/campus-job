package com.campusjob.service;

import com.campusjob.common.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.PageResult;
import com.campusjob.common.UserContext;
import com.campusjob.entity.SysNotice;
import com.campusjob.mapper.SysNoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final SysNoticeMapper noticeMapper;

    /**
     * 公告分页：公开接口只看已发布，管理员可看全部
     */
    public PageResult<SysNotice> page(long current, long size, String keyword, Integer status) {
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<SysNotice>()
                .like(StringUtils.hasText(keyword), SysNotice::getTitle, keyword)
                .orderByDesc(SysNotice::getCreateTime);
        if (UserContext.getRole() != null && UserContext.getRole() == Const.ROLE_ADMIN) {
            wrapper.eq(status != null, SysNotice::getStatus, status);
        } else {
            wrapper.eq(SysNotice::getStatus, Const.NOTICE_PUBLISHED);
        }
        Page<SysNotice> page = noticeMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public void create(SysNotice form) {
        if (!StringUtils.hasText(form.getTitle()) || !StringUtils.hasText(form.getContent())) {
            throw new BusinessException("请填写公告标题与正文");
        }
        SysNotice notice = new SysNotice();
        notice.setTitle(form.getTitle());
        notice.setContent(form.getContent());
        notice.setStatus(form.getStatus() == null ? Const.NOTICE_PUBLISHED : form.getStatus());
        notice.setPublisherId(UserContext.getUserId());
        noticeMapper.insert(notice);
    }

    public void update(Long id, SysNotice form) {
        SysNotice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        notice.setTitle(form.getTitle());
        notice.setContent(form.getContent());
        if (form.getStatus() != null) {
            notice.setStatus(form.getStatus());
        }
        noticeMapper.updateById(notice);
    }

    public void delete(Long id) {
        if (noticeMapper.selectById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        noticeMapper.deleteById(id);
    }
}