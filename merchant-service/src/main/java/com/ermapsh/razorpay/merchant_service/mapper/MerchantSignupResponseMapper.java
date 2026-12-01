package com.ermapsh.razorpay.merchant_service.mapper;

import com.ermapsh.razorpay.merchant_service.dto.request.MerchantSignupRequest;
import com.ermapsh.razorpay.merchant_service.dto.response.MerchantSignupResponse;
import com.ermapsh.razorpay.merchant_service.entity.Merchant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;


@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MerchantSignupResponseMapper {

    Merchant toEntityFromSignupRequest(MerchantSignupRequest request);
    MerchantSignupResponse MerchantToSignupResponse(Merchant merchant);
}
