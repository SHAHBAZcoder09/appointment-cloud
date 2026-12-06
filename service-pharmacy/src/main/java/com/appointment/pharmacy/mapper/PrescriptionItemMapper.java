package com.appointment.pharmacy.mapper;

import com.appointment.pharmacy.entity.PrescriptionItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrescriptionItemMapper extends BaseMapper<PrescriptionItem> {

    @Insert("<script>INSERT INTO t_prescription_item (prescription_id, medicine_id, dosage, quantity) VALUES " +
            "<foreach collection='items' item='i' separator=','>" +
            "(#{i.prescriptionId}, #{i.medicineId}, #{i.dosage}, #{i.quantity})" +
            "</foreach></script>")
    int insertBatch(@Param("items") List<PrescriptionItem> items);
}
