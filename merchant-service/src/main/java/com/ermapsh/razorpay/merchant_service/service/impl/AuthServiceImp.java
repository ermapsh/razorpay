package com.ermapsh.razorpay.merchant_service.service.impl;

import com.ermapsh.razorpay.common_lib.enums.MerchantStatus;
import com.ermapsh.razorpay.common_lib.enums.UserRole;
import com.ermapsh.razorpay.common_lib.exception.DuplicateResourceException;
import com.ermapsh.razorpay.common_lib.exception.ResourceNotFoundException;
import com.ermapsh.razorpay.merchant_service.dto.request.AppUserLogInRequest;
import com.ermapsh.razorpay.merchant_service.dto.request.MerchantSignupRequest;
import com.ermapsh.razorpay.merchant_service.dto.response.AppUserLogInResponse;
import com.ermapsh.razorpay.merchant_service.dto.response.MerchantSignupResponse;
import com.ermapsh.razorpay.merchant_service.entity.AppUser;
import com.ermapsh.razorpay.merchant_service.entity.Merchant;
import com.ermapsh.razorpay.merchant_service.mapper.MerchantSignupResponseMapper;
import com.ermapsh.razorpay.merchant_service.repository.AppUserRepository;
import com.ermapsh.razorpay.merchant_service.repository.MerchantRepository;
import com.ermapsh.razorpay.merchant_service.security.JwtUtil;
import com.ermapsh.razorpay.merchant_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImp implements AuthService {

    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;
    private final MerchantSignupResponseMapper merchantMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public MerchantSignupResponse signup(MerchantSignupRequest request) {
        // Check if the email already exists
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists "  + request.email());
        }

        if (merchantRepository.existsByBusinessName(request.businessName())) {
            throw new DuplicateResourceException(
                    "Business name already exists: " + request.businessName()
            );
        }


        // Create a new merchant entity and save it to the database
        /*
        Merchant merchant = Merchant.builder()
                .name(request.name())
                .businessType(request.businessType())
                .businessName(request.businessName())
                .email(request.email())
                .build();
         */

        Merchant merchant = merchantMapper.toEntityFromSignupRequest(request);
        merchant.setStatus(MerchantStatus.PENDING_KYC);
        Merchant savedMerchant = merchantRepository.save(merchant);

        // need to create an app user after merchant is created and save it to the database
        AppUser appuser = AppUser.builder()
                .merchant(savedMerchant)
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .userRole(UserRole.valueOf("ADMIN"))
                .build();

        appUserRepository.save(appuser);

//        return new MerchantSignupResponse(savedMerchant.getId(), savedMerchant.getName(),
//                savedMerchant.getBusinessType(), savedMerchant.getBusinessName(), savedMerchant.getEmail(), savedMerchant.getStatus());
        return merchantMapper.MerchantToSignupResponse(savedMerchant);
    }

    @Override
    public AppUserLogInResponse login(AppUserLogInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        AppUser appUser = appUserRepository.findByEmail(request.email()).orElseThrow(()->
                new ResourceNotFoundException("User not found:"+ request.email())
        );

        String token = jwtUtil.generateAccessToken(request.email(), appUser.getMerchant().getId(),
                appUser.getUserRole().toString());

        return new AppUserLogInResponse(token);
    }
}
