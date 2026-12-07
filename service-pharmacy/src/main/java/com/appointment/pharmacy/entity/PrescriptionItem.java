package com.appointment.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("t_prescription_item")
public class PrescriptionItem implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer prescriptionId;
    private Integer medicineId;
    private String dosage;
    private Integer quantity;
    private BigDecimal doseAmount;
    private String doseUnit;
    private Integer timesPerDay;
    private Integer durationDays;

    @TableField(exist = false)
    private String medicineName;

    @TableField(exist = false)
    private BigDecimal price;
}
