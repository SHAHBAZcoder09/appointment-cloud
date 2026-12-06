package com.appointment.pharmacy.mapper;

import com.appointment.pharmacy.entity.OrderItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Insert("<script>INSERT INTO t_order_item (order_id, medicine_id, quantity, price) VALUES " +
            "<foreach collection='items' item='i' separator=','>" +
            "(#{i.orderId}, #{i.medicineId}, #{i.quantity}, #{i.price})" +
            "</foreach></script>")
    int insertBatch(@Param("items") List<OrderItem> items);
}
