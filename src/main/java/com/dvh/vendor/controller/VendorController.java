package com.dvh.vendor.controller;

import com.dvh.common.APIResponse;
import com.dvh.common.ErrorResponse;
import com.dvh.vendor.dto.request.VendorCreateRequest;
import com.dvh.vendor.dto.response.VendorResponse;
import com.dvh.vendor.service.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/vendors")

public class VendorController implements VendorAPI{

    private final VendorService vendorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','VENDOR')")
    public ResponseEntity<APIResponse<VendorResponse>> createVendor(@Valid @RequestBody VendorCreateRequest createRequest){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        log.info("Logged-in user: {}", userEmail );

        VendorResponse response = vendorService.createVendor(createRequest, userEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new APIResponse<>(true,"Vendor created successfully",response));
    }
}
