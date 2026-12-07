package com.appointment.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("t_prescription")
public class Prescription implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer appointmentId;
    private Integer patientId;
    private String patientName;
    private String doctorName;
    private String status;
    private String rejectReason;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private List<PrescriptionItem> items;
}
