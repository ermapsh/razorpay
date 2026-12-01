package com.ermapsh.razorpay.payment_service.config;

import com.ermapsh.razorpay.common_lib.enums.PaymentMethod;
import com.ermapsh.razorpay.payment_service.gateway.PaymentAdapter;
import com.ermapsh.razorpay.payment_service.gateway.adapter.CardPaymentAdapter;
import com.ermapsh.razorpay.payment_service.gateway.adapter.NetBankingAdapter;
import com.ermapsh.razorpay.payment_service.gateway.adapter.UpiPaymentAdapter;
import com.ermapsh.razorpay.payment_service.gateway.adapter.WalletPaymentAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class PaymentAdapterConfig {

    private final NetBankingAdapter netBankingAdapter;
    private final CardPaymentAdapter cardPaymentAdapter;
    private final UpiPaymentAdapter upiPaymentAdapter;
    private final WalletPaymentAdapter walletPaymentAdapter;

    @Bean
    Map<PaymentMethod, PaymentAdapter> paymentAdapterMap(){
        return Map.of(
                PaymentMethod.CARD,cardPaymentAdapter,
                PaymentMethod.UPI, upiPaymentAdapter,
                PaymentMethod.NET_BANKING, netBankingAdapter,
                PaymentMethod.WALLET, walletPaymentAdapter
        );
    }

}
