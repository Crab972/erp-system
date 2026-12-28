package com.erp.controller;

import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.Result;
import com.erp.mapper.InvInventoryMapper;
import com.erp.mapper.InvWarehouseMapper;
import com.erp.mapper.OrdOrderMapper;
import com.erp.entity.InvInventory;
import com.erp.entity.InvWarehouse;
import com.erp.entity.OrdOrder;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Resource
    private InvInventoryMapper invInventoryMapper;

    @Resource
    private InvWarehouseMapper invWarehouseMapper;

    @Resource
    private OrdOrderMapper ordOrderMapper;

    @GetMapping("/export/{type}")
    public void export(@PathVariable String type, HttpServletResponse response) throws Exception {
        ExcelWriter writer = null;
        String fileName;

        switch (type) {
            case "overview" -> {
                fileName = "库存概况_%s.xlsx".formatted(LocalDate.now());
                writer = exportOverview();
            }
            case "order" -> {
                fileName = "订单统计_%s.xlsx".formatted(LocalDate.now());
                writer = exportOrder();
            }
            case "inventory" -> {
                fileName = "库存明细_%s.xlsx".formatted(LocalDate.now());
                writer = exportInventory();
            }
            default -> throw new IllegalArgumentException("不支持的导出类型: " + type);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20"));

        ServletOutputStream out = response.getOutputStream();
        writer.flush(out, true);
        writer.close();
        out.close();
    }

    private ExcelWriter exportOverview() {
        List<InvWarehouse> warehouses = invWarehouseMapper.selectList(null);
        List<InvInventory> inventoryList = invInventoryMapper
                .pageWithDetail(new Page<>(1, 10000), null).getRecords();

        Map<Long, String> whNameMap = warehouses.stream()
                .collect(Collectors.toMap(InvWarehouse::getId, InvWarehouse::getWarehouseName, (a, b) -> a));

        // 按仓库汇总库存数量
        Map<String, java.math.BigDecimal> whQuantity = new LinkedHashMap<>();
        for (InvInventory inv : inventoryList) {
            String whName = whNameMap.getOrDefault(inv.getWarehouseId(), "未知仓库");
            whQuantity.merge(whName, inv.getQuantity(), java.math.BigDecimal::add);
        }

        List<Map<String, Object>> rows = new java.util.ArrayList<>();
        for (Map.Entry<String, java.math.BigDecimal> entry : whQuantity.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("仓库名称", entry.getKey());
            row.put("库存总量", entry.getValue().doubleValue());
            rows.add(row);
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.addHeaderAlias("仓库名称", "仓库名称");
        writer.addHeaderAlias("库存总量", "库存总量");
        writer.write(rows, true);
        writer.autoSizeColumnAll();
        return writer;
    }

    private ExcelWriter exportOrder() {
        List<OrdOrder> orders = ordOrderMapper.selectList(null);

        String[] statusNames = {"待审核", "生产中", "已完成", "已取消"};

        Map<String, Long> monthlyCount = new LinkedHashMap<>();
        for (OrdOrder o : orders) {
            if (o.getOrderDate() != null) {
                String month = o.getOrderDate().toString().substring(0, 7);
                monthlyCount.merge(month, 1L, Long::sum);
            }
        }

        List<Map<String, Object>> rows = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> entry : monthlyCount.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("月份", entry.getKey());
            row.put("订单数", entry.getValue());
            rows.add(row);
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.addHeaderAlias("月份", "月份");
        writer.addHeaderAlias("订单数", "订单数");
        writer.write(rows, true);
        writer.autoSizeColumnAll();
        return writer;
    }

    private ExcelWriter exportInventory() {
        List<InvInventory> inventoryList = invInventoryMapper
                .pageWithDetail(new Page<>(1, 10000), null).getRecords();

        List<Map<String, Object>> rows = new java.util.ArrayList<>();
        for (InvInventory inv : inventoryList) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("物料名称", inv.getMaterialName() != null ? inv.getMaterialName() : "未知物料");
            row.put("物料编码", inv.getMaterialCode() != null ? inv.getMaterialCode() : "");
            row.put("单位", inv.getMaterialUnit() != null ? inv.getMaterialUnit() : "");
            row.put("仓库名称", inv.getWarehouseName() != null ? inv.getWarehouseName() : "");
            row.put("库存数量", inv.getQuantity() != null ? inv.getQuantity().doubleValue() : 0);
            row.put("可用数量", inv.getAvailableQuantity() != null ? inv.getAvailableQuantity().doubleValue() : 0);
            rows.add(row);
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.addHeaderAlias("物料名称", "物料名称");
        writer.addHeaderAlias("物料编码", "物料编码");
        writer.addHeaderAlias("单位", "单位");
        writer.addHeaderAlias("仓库名称", "仓库名称");
        writer.addHeaderAlias("库存数量", "库存数量");
        writer.addHeaderAlias("可用数量", "可用数量");
        writer.write(rows, true);
        writer.autoSizeColumnAll();
        return writer;
    }
}
