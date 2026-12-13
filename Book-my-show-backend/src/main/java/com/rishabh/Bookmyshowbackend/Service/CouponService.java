package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.Exceptions.BusinessRuleException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Evaluates promotional coupon codes for movie bookings.
 */
@Service
public class CouponService {

    public record CouponInfo(String code, String description, BigDecimal minAmount) {}

    public List<CouponInfo> getAvailableCoupons() {
        return List.of(
                new CouponInfo("START100", "Flat ₹100 off on bookings of ₹300 or more", new BigDecimal("300.00")),
                new CouponInfo("BMS10", "10% off up to ₹150 on any booking", new BigDecimal("100.00")),
                new CouponInfo("FIRST50", "Flat ₹50 off on bookings of ₹150 or more", new BigDecimal("150.00"))
        );
    }

    public BigDecimal calculateDiscount(String rawCode, BigDecimal baseAmount) {
        if (rawCode == null || rawCode.isBlank()) {
            return BigDecimal.ZERO;
        }
        String code = rawCode.trim().toUpperCase();
        return switch (code) {
            case "START100" -> {
                if (baseAmount.compareTo(new BigDecimal("300.00")) < 0) {
                    throw new BusinessRuleException("Coupon START100 requires a minimum ticket subtotal of ₹300");
                }
                yield new BigDecimal("100.00").min(baseAmount);
            }
            case "FIRST50" -> {
                if (baseAmount.compareTo(new BigDecimal("150.00")) < 0) {
                    throw new BusinessRuleException("Coupon FIRST50 requires a minimum ticket subtotal of ₹150");
                }
                yield new BigDecimal("50.00").min(baseAmount);
            }
            case "BMS10" -> {
                if (baseAmount.compareTo(new BigDecimal("100.00")) < 0) {
                    throw new BusinessRuleException("Coupon BMS10 requires a minimum ticket subtotal of ₹100");
                }
                BigDecimal tenPercent = baseAmount.multiply(new BigDecimal("0.10"))
                        .setScale(2, RoundingMode.HALF_UP);
                yield tenPercent.min(new BigDecimal("150.00"));
            }
            default -> throw new BusinessRuleException("Invalid coupon code: " + code);
        };
    }
}
