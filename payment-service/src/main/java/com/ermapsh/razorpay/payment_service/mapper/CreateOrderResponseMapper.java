package com.ermapsh.razorpay.payment_service.mapper;

import com.ermapsh.razorpay.payment_service.dto.response.CreateOrderResponse;
import com.ermapsh.razorpay.payment_service.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CreateOrderResponseMapper {

    CreateOrderResponse toResponse(Order order);
}
