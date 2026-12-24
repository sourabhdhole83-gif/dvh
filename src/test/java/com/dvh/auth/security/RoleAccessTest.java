package com.dvh.auth.security;

import com.dvh.user.constants.Role;
import com.dvh.user.controller.UserController;
import com.dvh.user.entity.User;
import com.dvh.user.service.UserService;
import com.dvh.vendor.controller.VendorController;
import com.dvh.vendor.dto.request.VendorCreateRequest;
import com.dvh.vendor.service.VendorService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringJUnitConfig(RoleAccessTest.TestConfig.class)
class RoleAccessTest {

    @Configuration
    @EnableMethodSecurity(proxyTargetClass = true)
    static class TestConfig {
        @Bean VendorService vendorService() { return Mockito.mock(VendorService.class); }
        @Bean UserService userService() { return Mockito.mock(UserService.class); }
        @Bean VendorController vendorController(VendorService s) { return new VendorController(s); }
        @Bean UserController userController(UserService s) { return new UserController(s); }
    }

    @Autowired private VendorController vendorController;
    @Autowired private UserController userController;

    @AfterEach
    void clear() { SecurityContextHolder.clearContext(); }


    private void loginAs(Role role, Long id) {
        User user = User.builder().id(id).email("t@mail.com").role(role).build();
        CustomUserDetails details = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
    }

    private VendorCreateRequest vendorRequest() {
        return VendorCreateRequest.builder().businessName("Hello Car").businessAddress("Bhawarkuan")
                .city("INDORE").gstNumber("23AAAAA0000A1Z5").build();
    }

    @Test
    void customerCallingVendorEndpoint_isAllowed() {
        loginAs(Role.CUSTOMER, 1L);
        assertThatCode(() -> vendorController.createVendor(vendorRequest()))
                .doesNotThrowAnyException();
    }

    @Test
    void vendorCallingVendorEndpoint_isAllowed() {
        loginAs(Role.VENDOR, 2L);
        assertThatCode(() -> vendorController.createVendor(vendorRequest()))
                .doesNotThrowAnyException();
    }

    @Test
    void userReadingOwnProfile_isAllowed() {
        loginAs(Role.CUSTOMER, 5L);
        assertThatCode(() -> userController.getUserById(5L)).doesNotThrowAnyException();
    }

    @Test
    void userReadingSomeoneElsesProfile_isForbidden() {
        loginAs(Role.CUSTOMER, 5L);
        assertThatThrownBy(() -> userController.getUserById(6L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void adminReadingAnyProfile_isAllowed() {
        loginAs(Role.ADMIN, 1L);
        assertThatCode(() -> userController.getUserById(99L)).doesNotThrowAnyException();
    }

    @Test
    void adminCallingVendorEndpoint_isForbidden() {
        loginAs(Role.ADMIN, 1L);
        assertThatThrownBy(() -> vendorController.createVendor(vendorRequest()))
                .isInstanceOf(AccessDeniedException.class);
    }
}