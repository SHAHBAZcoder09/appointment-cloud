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
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import feign.FeignException;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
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

        validateItems(request.getItems());

        Long active = prescriptionMapper.selectCount(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getAppointmentId, appointment.getId())
                .ne(Prescription::getStatus, "REJECTED"));
        if (active != null && active > 0) {
            throw new BizException(400, "This visit already has a prescription");
        }

        Map<Integer, Medicine> medicinesById = loadAndCheckMedicines(request.getItems());

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(appointment.getId());
        prescription.setPatientId(appointment.getPatientId());
        prescription.setPatientName(patientName);
        prescription.setDoctorName(actualDoctor);
        prescription.setStatus("RECEIVED");
        prescription.setCreateTime(LocalDateTime.now());
        prescriptionMapper.insert(prescription);

        List<PrescriptionItem> items = buildItems(prescription.getId(), request.getItems(), medicinesById);

        if (!items.isEmpty()) {
            prescriptionItemMapper.insertBatch(items);
        }
        prescription.setItems(items);
        return prescription;
    }

    @Override
    public Prescription findPrescription(Integer id) {
        return prescriptionMapper.selectById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"medicines", "prescriptions", "orders"}, allEntries = true)
    public Prescription resubmitPrescription(Integer id, PrescriptionRequest request) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) throw new BizException(404, "Prescription not found");
        if (!"REJECTED".equals(prescription.getStatus())) {
            throw new BizException(400, "Only rejected prescriptions can be edited");
        }
        if (request == null || request.getDoctorName() == null
                || !request.getDoctorName().equals(prescription.getDoctorName())) {
            throw new BizException(403, "You can only edit your own prescriptions");
        }
        Long otherActive = prescriptionMapper.selectCount(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getAppointmentId, prescription.getAppointmentId())
                .ne(Prescription::getId, prescription.getId())
                .ne(Prescription::getStatus, "REJECTED"));
        if (otherActive != null && otherActive > 0) {
            throw new BizException(400, "This visit already has another prescription");
        }

        validateItems(request.getItems());
        Map<Integer, Medicine> medicinesById = loadAndCheckMedicines(request.getItems());

        prescriptionItemMapper.delete(new LambdaQueryWrapper<PrescriptionItem>()
                .eq(PrescriptionItem::getPrescriptionId, prescription.getId()));
        List<PrescriptionItem> items = buildItems(prescription.getId(), request.getItems(), medicinesById);
        if (!items.isEmpty()) {
            prescriptionItemMapper.insertBatch(items);
        }

        prescriptionMapper.update(null, new UpdateWrapper<Prescription>()
                .eq("id", prescription.getId())
                .set("status", "RECEIVED")
                .set("reject_reason", null));
        prescription.setStatus("RECEIVED");
        prescription.setRejectReason(null);
        prescription.setItems(items);
        return prescription;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"medicines", "prescriptions", "orders"}, allEntries = true)
    public Prescription reviewPrescription(Integer id, String decision, String reason) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) throw new BizException(404, "Prescription not found");
        if (!"RECEIVED".equals(prescription.getStatus())) {
            throw new BizException(400, "Only received prescriptions can be reviewed");
        }
        String next = decision == null ? "" : decision.trim().toUpperCase();
        if (!"APPROVED".equals(next) && !"REJECTED".equals(next)) {
            throw new BizException(400, "Decision must be APPROVED or REJECTED");
        }
        prescription.setStatus(next);
        prescription.setRejectReason("REJECTED".equals(next) ? reason : null);
        prescriptionMapper.updateById(prescription);
        return enrich(prescription);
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
        if (!"APPROVED".equals(prescription.getStatus())) {
            throw new BizException(400, "This prescription is not approved for pickup");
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
                    .setSql("reserved_stock = reserved_stock + " + item.getQuantity())
                    .eq(Medicine::getId, medicine.getId())
                    .apply("stock - reserved_stock >= " + item.getQuantity()));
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
        order.setStatus("RESERVED");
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
                "RESERVED", Set.of("READY", "CANCELLED"),
                "READY", Set.of("DISPENSED", "CANCELLED"),
                "DISPENSED", Set.of(),
                "CANCELLED", Set.of()
        );
        if (!allowed.getOrDefault(order.getStatus(), Set.of()).contains(next)) {
            throw new BizException(400, "Cannot change " + order.getStatus() + " to " + next);
        }

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        if ("DISPENSED".equals(next)) {
            for (OrderItem item : items) {
                int updated = medicineMapper.update(null, new LambdaUpdateWrapper<Medicine>()
                        .setSql("stock = stock - " + item.getQuantity()
                                + ", reserved_stock = reserved_stock - " + item.getQuantity())
                        .eq(Medicine::getId, item.getMedicineId())
                        .apply("stock >= " + item.getQuantity())
                        .apply("reserved_stock >= " + item.getQuantity()));
                if (updated == 0) {
                    throw new BizException(400, "Reserved stock is no longer available");
                }
            }
            Prescription prescription = prescriptionMapper.selectById(order.getPrescriptionId());
            if (prescription != null) {
                prescription.setStatus("DISPENSED");
                prescriptionMapper.updateById(prescription);
            }
        } else if ("CANCELLED".equals(next)) {
            for (OrderItem item : items) {
                medicineMapper.update(null, new LambdaUpdateWrapper<Medicine>()
                        .setSql("reserved_stock = reserved_stock - " + item.getQuantity())
                        .eq(Medicine::getId, item.getMedicineId())
                        .ge(Medicine::getReservedStock, item.getQuantity()));
            }
            Prescription prescription = prescriptionMapper.selectById(order.getPrescriptionId());
            if (prescription != null && "ORDERED".equals(prescription.getStatus())) {
                prescription.setStatus("APPROVED");
                prescriptionMapper.updateById(prescription);
            }
        }

        order.setStatus(next);
        pharmacyOrderMapper.updateById(order);
        return enrich(order);
    }

    private void validateItems(List<ItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new BizException(400, "At least one medicine is required");
        }
        Set<Integer> seen = new HashSet<>();
        for (ItemRequest item : items) {
            if (item == null || item.getMedicineId() == null) {
                throw new BizException(400, "Each medicine needs a medicine and a positive quantity");
            }
            if (!seen.add(item.getMedicineId())) {
                throw new BizException(400, "Each medicine can only be added once");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new BizException(400, "Each medicine needs a medicine and a positive quantity");
            }
            boolean structured = item.getDoseAmount() != null
                    || (item.getDoseUnit() != null && !item.getDoseUnit().isBlank())
                    || item.getTimesPerDay() != null || item.getDurationDays() != null;
            if (structured) {
                if (item.getDoseAmount() == null || item.getDoseAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BizException(400, "Dose must be positive");
                }
                if (item.getDoseUnit() == null || item.getDoseUnit().isBlank()) {
                    throw new BizException(400, "Dose unit is required");
                }
                if (item.getTimesPerDay() == null || item.getTimesPerDay() < 1 || item.getTimesPerDay() > 4) {
                    throw new BizException(400, "Times per day must be between 1 and 4");
                }
                if (item.getDurationDays() == null || item.getDurationDays() < 1 || item.getDurationDays() > 90) {
                    throw new BizException(400, "Duration must be between 1 and 90 days");
                }
            }
        }
    }

    private Map<Integer, Medicine> loadAndCheckMedicines(List<ItemRequest> items) {
        List<Integer> medicineIds = items.stream()
                .map(ItemRequest::getMedicineId).distinct().toList();
        Map<Integer, Medicine> medicinesById = medicineMapper.selectBatchIds(medicineIds).stream()
                .collect(Collectors.toMap(Medicine::getId, m -> m, (a, b) -> a));
        for (ItemRequest item : items) {
            Medicine medicine = medicinesById.get(item.getMedicineId());
            if (medicine == null || Boolean.FALSE.equals(medicine.getActive())) {
                throw new BizException(404, "Medicine not found");
            }
        }
        return medicinesById;
    }

    private List<PrescriptionItem> buildItems(Integer prescriptionId, List<ItemRequest> requestItems,
                                              Map<Integer, Medicine> medicinesById) {
        List<PrescriptionItem> items = new ArrayList<>();
        for (ItemRequest requestItem : requestItems) {
            Medicine medicine = medicinesById.get(requestItem.getMedicineId());
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescriptionId(prescriptionId);
            item.setMedicineId(medicine.getId());
            item.setDosage(composeDosage(requestItem));
            item.setQuantity(requestItem.getQuantity());
            item.setDoseAmount(requestItem.getDoseAmount());
            item.setDoseUnit(requestItem.getDoseUnit() == null ? null : requestItem.getDoseUnit().trim());
            item.setTimesPerDay(requestItem.getTimesPerDay());
            item.setDurationDays(requestItem.getDurationDays());
            item.setMedicineName(medicine.getName());
            item.setPrice(medicine.getPrice());
            items.add(item);
        }
        return items;
    }

    private String composeDosage(ItemRequest item) {
        if (item.getDosage() != null && !item.getDosage().isBlank()) {
            return item.getDosage().trim();
        }
        if (item.getDoseAmount() == null || item.getTimesPerDay() == null
                || item.getDurationDays() == null) {
            return "";
        }
        String unit = item.getDoseUnit() == null ? "" : item.getDoseUnit().trim();
        return item.getDoseAmount().stripTrailingZeros().toPlainString()
                + (unit.isEmpty() ? "" : " " + unit)
                + " · " + item.getTimesPerDay() + "×/day · " + item.getDurationDays() + " days";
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
