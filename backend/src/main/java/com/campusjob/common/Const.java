package com.campusjob.common;

/**
 * 状态与枚举常量，取值唯一来源见说明书 5.5 节
 */
public final class Const {

    private Const() {
    }

    /** 角色 */
    public static final int ROLE_STUDENT = 1;
    public static final int ROLE_ENTERPRISE = 2;
    public static final int ROLE_ADMIN = 3;

    /** 账号状态 */
    public static final int USER_NORMAL = 1;
    public static final int USER_DISABLED = 0;

    /** 审核状态：0 待审核，1 通过，2 驳回 */
    public static final int AUDIT_PENDING = 0;
    public static final int AUDIT_PASS = 1;
    public static final int AUDIT_REJECT = 2;

    /** 岗位状态 */
    public static final int JOB_OPEN = 1;
    public static final int JOB_CLOSED = 0;

    /** 投递状态：0 待查看，1 已查看，2 已录用，3 已拒绝 */
    public static final int DELIVERY_UNREAD = 0;
    public static final int DELIVERY_READ = 1;
    public static final int DELIVERY_HIRED = 2;
    public static final int DELIVERY_REJECTED = 3;

    /** 评价方向 */
    public static final int DIRECTION_STUDENT_TO_ENT = 1;
    public static final int DIRECTION_ENT_TO_STUDENT = 2;

    /** 消息类型：1 系统，2 投递，3 审核 */
    public static final int MSG_SYSTEM = 1;
    public static final int MSG_DELIVERY = 2;
    public static final int MSG_AUDIT = 3;

    /** 已读状态 */
    public static final int MSG_UNREAD = 0;
    public static final int MSG_READ = 1;

    /** 公告状态 */
    public static final int NOTICE_PUBLISHED = 1;
    public static final int NOTICE_DRAFT = 0;

    /** 课程演示用固定验证码 */
    public static final String DEMO_CODE = "123456";
}