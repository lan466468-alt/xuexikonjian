package com.example.SecondStore.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class OrderStatusUtil {

    public static final int PENDING_PAYMENT = 0;
    public static final int CANCELED = 1;
    public static final int PENDING_SHIPMENT = 2;
    public static final int IN_TRANSIT = 3;
    public static final int RECEIVED = 4;
    public static final int RETURN_REVIEWING = 5;
    public static final int REFUNDED = 6;
    public static final int RETURN_REJECTED = 7;
    public static final int COMPLETED = 8;

    private OrderStatusUtil() {
    }

    public static Map<Integer, String> getStatusLabels() {
        Map<Integer, String> labels = new LinkedHashMap<>();
        labels.put(PENDING_PAYMENT, "待支付");
        labels.put(CANCELED, "已取消");
        labels.put(PENDING_SHIPMENT, "待发货");
        labels.put(IN_TRANSIT, "运输中");
        labels.put(RECEIVED, "已收货");
        labels.put(RETURN_REVIEWING, "退货审核中");
        labels.put(REFUNDED, "已退款");
        labels.put(RETURN_REJECTED, "拒绝退货");
        labels.put(COMPLETED, "已完成");
        return labels;
    }

    public static String getLabel(Integer status) {
        return getStatusLabels().getOrDefault(status, String.valueOf(status));
    }
}
