package com.ermapsh.razorpay.payment_service.service.impl;

import com.ermapsh.razorpay.common_lib.dto.PaymentSettlementView;
import com.ermapsh.razorpay.common_lib.enums.PaymentStatus;
import com.ermapsh.razorpay.payment_service.api.PaymentLookupService;
import com.ermapsh.razorpay.payment_service.entity.Payment;
import com.ermapsh.razorpay.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentLookupServiceImpl implements PaymentLookupService {

    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public List<PaymentSettlementView> findUnsettledCapturedPayments(UUID merchantId) {
        List<Payment> paymentList = paymentRepository.
                findByMerchantIdAndStatusForUpdate(merchantId, PaymentStatus.CAPTURED);

        return paymentList.stream().map(p ->
                new PaymentSettlementView(
                        p.getId(),
                        p.getMoney().getAmountUnits(),
                        0, // TODO: replace with actual values
                        p.getMoney().getCurrency()
                )).toList();
    }

    @Override
    @Transactional
    public void markSettled(List<UUID> paymentIds) {
        LocalDateTime now = LocalDateTime.now();
        List<Payment> payments = paymentRepository.findAllById(paymentIds);
        for (Payment payment : payments) {
            payment.setPaymentStatus(PaymentStatus.SETTLED);
            payment.setSettledAt(now);
        }
        paymentRepository.saveAll(payments);
    }
}
