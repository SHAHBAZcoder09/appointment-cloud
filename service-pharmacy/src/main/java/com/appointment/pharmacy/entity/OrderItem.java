package com.appointment.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("t_order_item")
public class OrderItem implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer orderId;
    private Integer medicineId;
    private Integer quantity;
    private BigDecimal price;

    @TableField(exist = false)
    private String medicineName;
}
