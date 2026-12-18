package com.campus.pet.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 业务单号生成：前缀 + 时间 + 随机位，唯一键兜底。
 */
public final class Codes {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter SECOND = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private Codes() {
    }

    public static String demandNo() {
        return "DM" + LocalDate.now().format(DAY) + random(4);
    }

    public static String orderNo() {
        return "BO" + LocalDateTime.now().format(SECOND) + random(3);
    }

    private static String random(int digits) {
        int bound = (int) Math.pow(10, digits);
        return String.format("%0" + digits + "d", ThreadLocalRandom.current().nextInt(bound));
    }
}
