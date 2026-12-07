package com.appointment.pharmacy.service.impl;

import com.appointment.common.entity.Appointment;
import com.appointment.common.entity.Result;
import com.appointment.common.exception.BizException;
import com.appointment.pharmacy.client.AppointmentClient;
import com.appointment.pharmacy.dto.ItemRequest;
import com.appointment.pharmacy.dto.OrderRequest;
import com.appointment.pharmacy.dto.PrescriptionRequest;
import com.appointment.pharmacy.entity.Medicine;
import com.appointment.pharmacy.entity.OrderItem;
import com.appointment.pharmacy.entity.PharmacyOrder;
import com.appointment.pharmacy.entity.Prescription;
import com.appointment.pharmacy.entity.PrescriptionItem;
import com.appointment.pharmacy.mapper.MedicineMapper;
import com.appointment.pharmacy.mapper.OrderItemMapper;
import com.appointment.pharmacy.mapper.PharmacyOrderMapper;
import com.appointment.pharmacy.mapper.PrescriptionItemMapper;
import com.appointment.pharmacy.mapper.PrescriptionMapper;
import com.appointment.pharmacy.service.IPharmacyService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import feign.FeignException;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PharmacyServiceImpl implements IPharmacyService {

    @Resource
    private MedicineMapper medicineMapper;

    @Resource
    private PrescriptionMapper prescriptionMapper;

    @Resource
    private PrescriptionItemMapper prescriptionItemMapper;

    @Resource
    private PharmacyOrderMapper pharmacyOrderMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private AppointmentClient appointmentClient;

    @Override
    @Cacheable(value = "medicines", key = "'all'")
    public List<Medicine> listMedicines() {
        return medicineMapper.selectList(new LambdaQueryWrapper<Medicine>()
                .orderByAsc(Medicine::getName));
    }

    @Override
    @CacheEvict(value = "medicines", allEntries = true)
    public Medicine addMedicine(Medicine medicine) {
        if (medicine == null || medicine.getName() == null || medicine.getName().isBlank()) {
            throw new BizException(400, "Medicine name is required");
        }
        if (medicine.getPrice() == null) {
            throw new BizException(400, "Price is required");
        }
        medicine.setId(null);
        if (medicine.getStock() == null) medicine.setStock(0);
        if (medicine.getPrescriptionRequired() == null) medicine.setPrescriptionRequired(Boolean.FALSE);
        medicine.setActive(Boolean.TRUE);
        if (medicine.getUnit() == null || medicine.getUnit().isBlank()) medicine.setUnit("unit");
        if (medicine.getCategory() == null || medicine.getCategory().isBlank()) medicine.setCategory("General");
        medicineMapper.insert(medicine);
        return medicine;
    }

    @Override
    @CacheEvict(value = "medicines", allEntries = true)
    public Medicine restock(Integer id, Integer delta) {
        if (delta == null || delta <= 0) throw new BizException(400, "Restock amount must be positive");
        Medicine medicine = medicineMapper.selectById(id);
        if (medicine == null) throw new BizException(404, "Medicine not found");
        medicineMapper.update(null, new LambdaUpdateWrapper<Medicine>()
                .setSql("stock = stock + " + delta)
                .eq(Medicine::getId, id));
        return medicineMapper.selectById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"medicines", "prescriptions", "orders"}, allEntries = true)
    public Prescription createPrescription(PrescriptionRequest request) {
        if (request == null || request.getAppointmentId() == null) {
            throw new BizException(400, "Appointment is required");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BizException(400, "At least one medicine is required");
        }

        Result<Appointment> appointmentResult;
        try {
            appointmentResult = appointmentClient.findById(request.getAppointmentId());
        } catch (FeignException e) {
            throw new BizException(503, "Appointment service is unavailable");
        }
        Appointment appointment = appointmentResult != null ? appointmentResult.getData() : null;
        if (appointment == null) throw new BizException(404, "Appointment not found");
        if (!"COMPLETED".equals(appointment.getStatus())) {
            throw new BizException(400, "Complete the visit before prescribing");
        }
        String actualDoctor = appointment.getSchedule() != null
                ? appointment.getSchedule().getDoctorName() : null;
        if (actualDoctor == null || request.getDoctorName() == null
                || !actualDoctor.equals(request.getDoctorName())) {
            throw new BizException(403, "You can only prescribe for your own appointments");
        }

        String patientName = appointment.getPatient() != null && appointment.getPatient().getName() != null
                ? appointment.getPatient().getName()
                : "Patient #" + appointment.getPatientId();

        for (ItemRequest requestItem : request.getItems()) {
            if (requestItem.getMedicineId() == null || requestItem.getQuantity() == null
                    || requestItem.getQuantity() <= 0) {
                throw new BizException(400, "Each medicine needs a medicine and a positive quantity");
            }
        }

        List<Integer> medicineIds = request.getItems().stream()
                .map(ItemRequest::getMedicineId).distinct().toList();
        Map<Integer, Medicine> medicinesById = medicineMapper.selectBatchIds(medicineIds).stream()
                .collect(Collectors.toMap(Medicine::getId, m -> m, (a, b) -> a));

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(appointment.getId());
        prescription.setPatientId(appointment.getPatientId());
        prescription.setPatientName(patientName);
        prescription.setDoctorName(actualDoctor);
        prescription.setStatus("ISSUED");
        prescription.setCreateTime(LocalDateTime.now());
        prescriptionMapper.insert(prescription);

        List<PrescriptionItem> items = new ArrayList<>();
        for (ItemRequest requestItem : request.getItems()) {
            Medicine medicine = medicinesById.get(requestItem.getMedicineId());
            if (medicine == null || Boolean.FALSE.equals(medicine.getActive())) {
                throw new BizException(404, "Medicine not found");
            }
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescriptionId(prescription.getId());
            item.setMedicineId(medicine.getId());
            item.setDosage(requestItem.getDosage() == null ? "" : requestItem.getDosage());
            item.setQuantity(requestItem.getQuantity());
            item.setMedicineName(medicine.getName());
            item.setPrice(medicine.getPrice());
            items.add(item);
        }

        if (!items.isEmpty()) {
            prescriptionItemMapper.insertBatch(items);
        }
        prescription.setItems(items);
        return prescription;
    }

    @Override
    @Cacheable(value = "prescriptions", key = "'patient:' + #p0")
    public List<Prescription> listPrescriptions(Integer patientId) {
        List<Prescription> list = prescriptionMapper.selectList(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getPatientId, patientId)
                .orderByDesc(Prescription::getId));
        return enrichPrescriptions(list);
    }

    @Override
    @Cacheable(value = "prescriptions", key = "'doctor:' + #p0")
    public List<Prescription> listPrescriptionsByDoctor(String doctorName) {
        List<Prescription> list = prescriptionMapper.selectList(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getDoctorName, doctorName)
                .orderByDesc(Prescription::getId));
        return enrichPrescriptions(list);
    }

    @Override
    @Cacheable(value = "prescriptions", key = "'all'")
    public List<Prescription> listAllPrescriptions() {
        List<Prescription> list = prescriptionMapper.selectList(new LambdaQueryWrapper<Prescription>()
                .orderByDesc(Prescription::getId));
        return enrichPrescriptions(list);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"medicines", "prescriptions", "orders"}, allEntries = true)
    public PharmacyOrder createOrder(OrderRequest request) {
        if (request == null || request.getPrescriptionId() == null) {
            throw new BizException(400, "Prescription is required");
        }
        Prescription prescription = prescriptionMapper.selectById(request.getPrescriptionId());
        if (prescription == null) throw new BizException(404, "Prescription not found");
        if (!"ISSUED".equals(prescription.getStatus())) {
            throw new BizException(400, "This prescription is already ordered");
        }

        List<PrescriptionItem> items = prescriptionItemMapper.selectList(
                new LambdaQueryWrapper<PrescriptionItem>()
                        .eq(PrescriptionItem::getPrescriptionId, prescription.getId()));
        if (items.isEmpty()) throw new BizException(400, "Prescription has no medicines");

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        List<Integer> medicineIds = items.stream()
                .map(PrescriptionItem::getMedicineId).distinct().toList();
        Map<Integer, Medicine> medicinesById = medicineMapper.selectBatchIds(medicineIds).stream()
                .collect(Collectors.toMap(Medicine::getId, m -> m, (a, b) -> a));
        for (PrescriptionItem item : items) {
            Medicine medicine = medicinesById.get(item.getMedicineId());
            if (medicine == null || Boolean.FALSE.equals(medicine.getActive())) {
                throw new BizException(404, "Medicine not available");
            }
            int updated = medicineMapper.update(null, new LambdaUpdateWrapper<Medicine>()
                    .setSql("stock = stock - " + item.getQuantity())
                    .eq(Medicine::getId, medicine.getId())
                    .ge(Medicine::getStock, item.getQuantity()));
            if (updated == 0) {
                throw new BizException(400, "Not enough stock for " + medicine.getName());
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setMedicineId(medicine.getId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(medicine.getPrice());
            orderItem.setMedicineName(medicine.getName());
            total = total.add(medicine.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderItems.add(orderItem);
        }

        PharmacyOrder order = new PharmacyOrder();
        order.setOrderNo("PH" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        order.setPrescriptionId(prescription.getId());
        order.setPatientId(prescription.getPatientId());
        order.setPatientName(prescription.getPatientName());
        order.setStatus("PLACED");
        order.setTotalAmount(total);
        order.setPickupType(request.getPickupType() == null || request.getPickupType().isBlank()
                ? "PICKUP" : request.getPickupType().toUpperCase());
        order.setCreateTime(LocalDateTime.now());
        pharmacyOrderMapper.insert(order);

        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
        }
        if (!orderItems.isEmpty()) {
            orderItemMapper.insertBatch(orderItems);
        }

        prescription.setStatus("ORDERED");
        prescriptionMapper.updateById(prescription);
        order.setItems(orderItems);
        return order;
    }

    @Override
    @Cacheable(value = "orders", key = "'patient:' + #p0")
    public List<PharmacyOrder> listOrders(Integer patientId) {
        List<PharmacyOrder> list = pharmacyOrderMapper.selectList(new LambdaQueryWrapper<PharmacyOrder>()
                .eq(PharmacyOrder::getPatientId, patientId)
                .orderByDesc(PharmacyOrder::getId));
        return enrichOrders(list);
    }

    @Override
    @Cacheable(value = "orders", key = "'all'")
    public List<PharmacyOrder> listAllOrders() {
        List<PharmacyOrder> list = pharmacyOrderMapper.selectList(new LambdaQueryWrapper<PharmacyOrder>()
                .orderByDesc(PharmacyOrder::getId));
        return enrichOrders(list);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"medicines", "prescriptions", "orders"}, allEntries = true)
    public PharmacyOrder updateOrderStatus(Integer id, String status) {
        PharmacyOrder order = pharmacyOrderMapper.selectById(id);
        if (order == null) throw new BizException(404, "Order not found");
        String next = status == null ? "" : status.trim().toUpperCase();
        Map<String, Set<String>> allowed = Map.of(
                "PLACED", Set.of("PREPARING", "CANCELLED"),
                "PREPARING", Set.of("READY", "CANCELLED"),
                "READY", Set.of("COMPLETED", "CANCELLED"),
                "COMPLETED", Set.of(),
                "CANCELLED", Set.of()
        );
        if (!allowed.getOrDefault(order.getStatus(), Set.of()).contains(next)) {
            throw new BizException(400, "Cannot change " + order.getStatus() + " to " + next);
        }

        if ("CANCELLED".equals(next)) {
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId()));
            for (OrderItem item : items) {
                medicineMapper.update(null, new LambdaUpdateWrapper<Medicine>()
                        .setSql("stock = stock + " + item.getQuantity())
                        .eq(Medicine::getId, item.getMedicineId()));
            }
            Prescription prescription = prescriptionMapper.selectById(order.getPrescriptionId());
            if (prescription != null && "ORDERED".equals(prescription.getStatus())) {
                prescription.setStatus("ISSUED");
                prescriptionMapper.updateById(prescription);
            }
        }

        order.setStatus(next);
        pharmacyOrderMapper.updateById(order);
        return enrich(order);
    }

    private Prescription enrich(Prescription prescription) {
        enrichPrescriptions(List.of(prescription));
        return prescription;
    }

    private List<Prescription> enrichPrescriptions(List<Prescription> list) {
        if (list.isEmpty()) return list;
        List<Integer> ids = list.stream().map(Prescription::getId).toList();
        List<PrescriptionItem> items = prescriptionItemMapper.selectList(
                new LambdaQueryWrapper<PrescriptionItem>()
                        .in(PrescriptionItem::getPrescriptionId, ids)
                        .orderByAsc(PrescriptionItem::getId));
        Map<Integer, List<PrescriptionItem>> byPrescription = items.stream()
                .collect(Collectors.groupingBy(PrescriptionItem::getPrescriptionId));
        Map<Integer, Medicine> medicines = loadMedicines(items.stream()
                .map(PrescriptionItem::getMedicineId).collect(Collectors.toSet()));
        for (PrescriptionItem item : items) {
            Medicine medicine = medicines.get(item.getMedicineId());
            if (medicine != null) {
                item.setMedicineName(medicine.getName());
                item.setPrice(medicine.getPrice());
            }
        }
        for (Prescription prescription : list) {
            prescription.setItems(byPrescription.getOrDefault(prescription.getId(), List.of()));
        }
        return list;
    }

    private PharmacyOrder enrich(PharmacyOrder order) {
        enrichOrders(List.of(order));
        return order;
    }

    private List<PharmacyOrder> enrichOrders(List<PharmacyOrder> list) {
        if (list.isEmpty()) return list;
        List<Integer> ids = list.stream().map(PharmacyOrder::getId).toList();
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, ids)
                .orderByAsc(OrderItem::getId));
        Map<Integer, List<OrderItem>> byOrder = items.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
        Map<Integer, Medicine> medicines = loadMedicines(items.stream()
                .map(OrderItem::getMedicineId).collect(Collectors.toSet()));
        for (OrderItem item : items) {
            Medicine medicine = medicines.get(item.getMedicineId());
            if (medicine != null) item.setMedicineName(medicine.getName());
        }
        for (PharmacyOrder order : list) {
            order.setItems(byOrder.getOrDefault(order.getId(), List.of()));
        }
        return list;
    }

    private Map<Integer, Medicine> loadMedicines(Set<Integer> ids) {
        if (ids.isEmpty()) return Map.of();
        return medicineMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Medicine::getId, m -> m, (a, b) -> a));
    }
}
