package com.campus.pet.common;

/**
 * 业务状态与角色常量，避免魔法字符串散落在各处。
 */
public final class Status {

    private Status() {
    }

    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_SITTER = "SITTER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String DEMAND_DRAFT = "DRAFT";
    public static final String DEMAND_PUBLISHED = "PUBLISHED";
    public static final String DEMAND_MATCHED = "MATCHED";
    public static final String DEMAND_CLOSED = "CLOSED";
    public static final String DEMAND_CANCELLED = "CANCELLED";

    public static final String ORDER_PENDING_PAY = "PENDING_PAY";
    public static final String ORDER_PAID = "PAID";
    public static final String ORDER_BOARDING = "BOARDING";
    public static final String ORDER_ABNORMAL = "ABNORMAL";
    public static final String ORDER_HANDOVER = "HANDOVER";
    public static final String ORDER_COMPLETED = "COMPLETED";
    public static final String ORDER_EARLY_ENDED = "EARLY_ENDED";

    public static final String APP_PENDING = "PENDING";
    public static final String APP_SELECTED = "SELECTED";
    public static final String APP_REJECTED = "REJECTED";

    public static final String VERIFY_NONE = "NONE";
    public static final String VERIFY_PENDING = "PENDING";
    public static final String VERIFY_APPROVED = "APPROVED";
    public static final String VERIFY_REJECTED = "REJECTED";
}
