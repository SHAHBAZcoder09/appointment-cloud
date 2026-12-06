package com.appointment.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("t_pharmacy_order")
public class PharmacyOrder implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String orderNo;
    private Integer prescriptionId;
    private Integer patientId;
    private String patientName;
    private String status;
    private BigDecimal totalAmount;
    private String pickupType;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private List<OrderItem> items;
}
