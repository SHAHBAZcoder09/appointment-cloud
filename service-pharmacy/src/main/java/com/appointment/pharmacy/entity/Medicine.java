package com.appointment.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("t_medicine")
public class Medicine implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String category;
    private String unit;
    private BigDecimal price;
    private Integer stock;
    private Integer reservedStock;
    private Boolean prescriptionRequired;
    private Boolean active;
}
