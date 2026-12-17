package com.shanwei.agri.controller;

import com.shanwei.agri.common.RequireRole;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.common.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmer/stats")
@RequiredArgsConstructor
@RequireRole("FARMER")
public class FarmerStatsController {

    private final JdbcTemplate jdbc;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Long uid = UserContext.userId();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("views", count("SELECT IFNULL(SUM(views),0) FROM product WHERE farmer_id=?", uid));
        data.put("productCount", count("SELECT COUNT(*) FROM product WHERE farmer_id=?", uid));
        data.put("onSaleCount", count("SELECT COUNT(*) FROM product WHERE farmer_id=? AND status='ON_SALE' AND audit_status='APPROVED'", uid));
        data.put("pendingAuditCount", count("SELECT COUNT(*) FROM product WHERE farmer_id=? AND audit_status='PENDING'", uid));
        data.put("pendingOrders", count("SELECT COUNT(*) FROM trade_order WHERE farmer_id=? AND status='PENDING'", uid));
        data.put("orderCount", count("SELECT COUNT(*) FROM trade_order WHERE farmer_id=? AND status IN ('ACCEPTED','COMPLETED')", uid));
        data.put("completedOrders", count("SELECT COUNT(*) FROM trade_order WHERE farmer_id=? AND status='COMPLETED'", uid));
        data.put("totalSales", jdbc.queryForObject(
                "SELECT IFNULL(SUM(total_amount),0) FROM trade_order WHERE farmer_id=? AND status IN ('ACCEPTED','COMPLETED')",
                BigDecimal.class, uid));
        data.put("pendingMessages", count("SELECT COUNT(*) FROM consult_message WHERE farmer_id=? AND status='PENDING'", uid));
        data.put("unrepliedReviews", count("SELECT COUNT(*) FROM review WHERE farmer_id=? AND (reply IS NULL OR reply='')", uid));
        data.put("lowStockCount", count("SELECT COUNT(*) FROM product WHERE farmer_id=? AND stock < 10", uid));
        return Result.ok(data);
    }

    /** 近 N 天店铺浏览量、订单成交量折线图数据 */
    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(@RequestParam(defaultValue = "7") int days) {
        Long uid = UserContext.userId();
        int n = Math.max(1, Math.min(days, 30));
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(n - 1L);
        Timestamp start = Timestamp.valueOf(startDate.atStartOfDay());

        Map<String, Long> viewMap = new HashMap<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT DATE(created_at) AS d, COUNT(*) AS c FROM view_log WHERE farmer_id=? AND created_at>=? GROUP BY DATE(created_at)",
                uid, start)) {
            viewMap.put(String.valueOf(row.get("d")), ((Number) row.get("c")).longValue());
        }
        Map<String, Long> orderMap = new HashMap<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT DATE(created_at) AS d, COUNT(*) AS c FROM trade_order WHERE farmer_id=? AND created_at>=? AND status IN ('ACCEPTED','COMPLETED') GROUP BY DATE(created_at)",
                uid, start)) {
            orderMap.put(String.valueOf(row.get("d")), ((Number) row.get("c")).longValue());
        }

        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("MM-dd");
        List<String> dates = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<Long> views = new ArrayList<>();
        List<Long> orders = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            LocalDate d = startDate.plusDays(i);
            String key = d.toString();
            dates.add(key);
            labels.add(d.format(labelFmt));
            views.add(viewMap.getOrDefault(key, 0L));
            orders.add(orderMap.getOrDefault(key, 0L));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("dates", dates);
        data.put("labels", labels);
        data.put("views", views);
        data.put("orders", orders);
        return Result.ok(data);
    }

    private Long count(String sql, Object... args) {
        Long value = jdbc.queryForObject(sql, Long.class, args);
        return value == null ? 0L : value;
    }
}
