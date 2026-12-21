package com.campusjob.vo;

import com.campusjob.common.PageResult;
import com.campusjob.entity.SysMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息分页：在标准分页结构上增加未读数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MessagePageVO extends PageResult<SysMessage> {

    private Long unread = 0L;
}