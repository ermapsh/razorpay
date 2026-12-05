package com.ermapsh.razorpay.operations_service.settlement;

import com.ermapsh.razorpay.common_lib.dto.PaymentSettlementView;
import com.ermapsh.razorpay.common_lib.dto.SettlementBankDetails;
import com.ermapsh.razorpay.common_lib.entity.Money;
import com.ermapsh.razorpay.common_lib.enums.EventAggregateType;
import com.ermapsh.razorpay.common_lib.enums.SettlementStatus;
import com.ermapsh.razorpay.common_lib.exception.ResourceNotFoundException;

import com.ermapsh.razorpay.operations_service.client.MerchantServiceClient;
import com.ermapsh.razorpay.operations_service.client.PaymentServiceClient;
import com.ermapsh.razorpay.operations_service.entity.Settlement;
import com.ermapsh.razorpay.operations_service.entity.SettlementPayment;
import com.ermapsh.razorpay.operations_service.entity.SettlementPaymentId;
import com.ermapsh.razorpay.operations_service.outbox.OutboxEventPublisher;
import com.ermapsh.razorpay.operations_service.repository.SettlementPaymentRepository;
import com.ermapsh.razorpay.operations_service.repository.SettlementRepository;
import com.ermapsh.razorpay.operations_service.settlement.dto.BankTransferResult;

//import com.ermapsh.razorpay.payment.api.PaymentLookupService;
//import com.ermapsh.razorpay.payment.entity.Payment;
//import com.ermapsh.razorpay.payment.outbox.OutboxEventPublisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Component
public class SettlementTransactionExecutor {

    private static final double FEE_RATE = 0.02;
    private static final double GST_RATE = 0.18;

    private final PaymentServiceClient paymentServiceClient;
    private final MerchantServiceClient merchantServiceClient;
    private final OutboxEventPublisher outboxEventPublisher;

    private final SettlementRepository settlementRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final BankTransferProcessorImpl bankTransferProcessor;


    @Transactional
    public void processForMerchant(UUID merchantId, LocalDate settlementDate) {

        List<PaymentSettlementView> unsettledCapturedPayments = paymentServiceClient.findUnsettledCaptured(merchantId);

        log.info("Processing {} unsettled payment for merchantId: {} on {} date",
                unsettledCapturedPayments.size(), merchantId, settlementDate);

        if (unsettledCapturedPayments.isEmpty()) return;

        Integer grossAmount = unsettledCapturedPayments.stream().
                map(PaymentSettlementView::amountUnits).
                reduce(Integer::sum).orElse(0);

        Money gross = Money.of(grossAmount, unsettledCapturedPayments.getFirst().currency());

        int fee = Math.toIntExact(Math.round(gross.getAmountUnits() * FEE_RATE));
        int gst = Math.toIntExact(Math.round(fee * GST_RATE));
        Money feeAmount = Money.of(fee, gross.getCurrency());
        Money gstAmount = Money.of(gst, gross.getCurrency());
        Money netAmount = gross.subtract(feeAmount).subtract(gstAmount);

        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .grossAmount(gross)
                .feeAmount(feeAmount)
                .gstAmount(gstAmount)
                .netAmount(netAmount)
                .status(SettlementStatus.INITIATED)
                .build();

        settlementRepository.save(settlement);
        try {
            List<SettlementPayment> links = new ArrayList<>();
            for (PaymentSettlementView p : unsettledCapturedPayments) {
                links.add(SettlementPayment.builder().
                        paymentId(new SettlementPaymentId(
                                settlement.getId(),
                                p.paymentId()
                        )).settlement(settlement).build());
            }
            settlementPaymentRepository.saveAll(links);

//            List<UUID> paymentIds = unsettledCapturedPayments.stream()
//                    .map(PaymentSettlementView::paymentId).toList();
//            paymentServiceClient.markSettled(paymentIds);

            SettlementBankDetails bankDetails = merchantServiceClient.
                    getSettlementBankDetails(merchantId);

            BankTransferResult bankTransferResult = bankTransferProcessor.
                    initiate(settlement.getId(), merchantId, netAmount,
                            bankDetails.accountNumber(), bankDetails.ifsc());
            settlement.setStatus(SettlementStatus.TRANSFER_PENDING);
            settlement.setBankReference(bankTransferResult.registrationRef());


        } catch (Exception e) {
            log.error("Settlement failed for settlementId, {} error: {}, on date: {}",
                    settlement.getId(), e.getMessage(), settlementDate);
            settlement.setStatus(SettlementStatus.FAILED);
        } finally {
            settlementRepository.save(settlement);
        }
    }

    public void resolveTransfer(UUID settlementId,
                                String errorCode, String errorDescription) {

        Settlement settlement = settlementRepository.findById(settlementId).orElseThrow(
                () -> new ResourceNotFoundException("Settlement not found for " + settlementId));

        if (settlement.getStatus() != SettlementStatus.TRANSFER_PENDING) {
            log.info("Settlement resolved, skipping for id: {}", settlement.getId());
            return;
        }

        if (errorCode == null) {
            settlement.setStatus(SettlementStatus.PROCESSED);
            settlement.setProcessedAt(LocalDateTime.now());
            settlement = settlementRepository.save(settlement);
            log.info("Settlement Processed successfully, settlement : {}", settlementId);

            List<SettlementPayment> list = settlementPaymentRepository.findBySettlement(settlement);
            List<UUID> paymentIds = list.stream().map(SettlementPayment::getPaymentId)
                    .map(SettlementPaymentId::getPaymentId)
                    .toList();

            paymentServiceClient.markSettled(paymentIds);

            outboxEventPublisher.publish(
                    EventAggregateType.SETTLEMENT,
                    settlementId,
                    "SETTLEMENT_PROCESSED",
                    Map.of(
                            "settlementId", settlementId,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    )
            );
        } else {
            settlement.setStatus(SettlementStatus.FAILED);
            settlement.setErrorCode("Error code = " + errorCode);
            settlement.setErrorDescription("Error= " + errorDescription);
            settlementRepository.save(settlement);
            log.info("Settlement Failed, settlement : {}", settlementId);
            outboxEventPublisher.publish(
                    EventAggregateType.SETTLEMENT,
                    settlementId,
                    "SETTLEMENT_FAILED",
                    Map.of(
                            "settlementId", settlementId,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    )
            );
        }

    }


}
