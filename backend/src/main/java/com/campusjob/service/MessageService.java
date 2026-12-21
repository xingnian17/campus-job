package com.campusjob.service;

import com.campusjob.common.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.UserContext;
import com.campusjob.entity.SysMessage;
import com.campusjob.mapper.SysMessageMapper;
import com.campusjob.vo.MessagePageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final SysMessageMapper messageMapper;

    public MessagePageVO page(long current, long size, Integer isRead) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<SysMessage>()
                .eq(SysMessage::getReceiverId, userId)
                .eq(isRead != null, SysMessage::getIsRead, isRead)
                .orderByDesc(SysMessage::getCreateTime);
        Page<SysMessage> page = messageMapper.selectPage(PageUtil.of(current, size), wrapper);

        MessagePageVO vo = new MessagePageVO();
        vo.setRecords(page.getRecords());
        vo.setTotal(page.getTotal());
        vo.setCurrent(current);
        vo.setSize(size);
        vo.setUnread(messageMapper.selectCount(new LambdaQueryWrapper<SysMessage>()
                .eq(SysMessage::getReceiverId, userId)
                .eq(SysMessage::getIsRead, Const.MSG_UNREAD)));
        return vo;
    }

    public void markRead(Long id) {
        SysMessage message = messageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }
        if (!message.getReceiverId().equals(UserContext.getUserId())) {
            throw new BusinessException("只能操作自己的消息");
        }
        message.setIsRead(Const.MSG_READ);
        messageMapper.updateById(message);
    }

    /**
     * 写入一条站内消息（系统发送时 senderId 置 0）
     */
    public void send(Long receiverId, Long senderId, String title, String content, int msgType) {
        if (receiverId == null) {
            return;
        }
        SysMessage message = new SysMessage();
        message.setReceiverId(receiverId);
        message.setSenderId(senderId == null ? 0L : senderId);
        message.setTitle(title);
        message.setContent(content);
        message.setMsgType(msgType);
        message.setIsRead(Const.MSG_UNREAD);
        messageMapper.insert(message);
    }
}