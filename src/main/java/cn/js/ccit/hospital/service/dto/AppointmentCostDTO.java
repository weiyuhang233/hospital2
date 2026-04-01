package cn.js.ccit.hospital.service.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AppointmentCostDTO {
    private BigDecimal registrationFee;
    private BigDecimal drugFee;
    private BigDecimal totalFee;
    private List<PricedPrescriptionItem> prescriptionItems;

    @Data
    @Builder
    public static class PricedPrescriptionItem {
        private String drugNameSnapshot;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal itemTotal;
    }
}
