package com.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.entity.InvInventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InvInventoryMapper extends BaseMapper<InvInventory> {

    @Select("<script>" +
            "SELECT i.*, w.warehouse_name AS warehouseName, m.material_name AS materialName, " +
            "m.material_code AS materialCode, m.unit AS materialUnit, m.safety_stock AS safetyStock, " +
            "p.product_name AS productName " +
            "FROM inv_inventory i " +
            "LEFT JOIN inv_warehouse w ON i.warehouse_id = w.id " +
            "LEFT JOIN prd_material m ON i.material_id = m.id " +
            "LEFT JOIN prd_product p ON i.product_id = p.id " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (m.material_name LIKE CONCAT('%', #{keyword}, '%') OR m.material_code LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            "</where>" +
            "ORDER BY m.material_name ASC" +
            "</script>")
    IPage<InvInventory> pageWithDetail(Page<InvInventory> page, @Param("keyword") String keyword);
}
