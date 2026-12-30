
package com.dsa.chat.controller;

import com.dsa.chat.domain.ForgotPasswordRequest;
import com.dsa.chat.domain.ResetPasswordRequest;
import com.dsa.chat.service.PasswordResetService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordResetControllerTest {

    @Mock
    private PasswordResetService service;

    @InjectMocks
    private PasswordResetController passwordResetController;

    private static final String EMAIL = "test@example.com";

    private static final String TOKEN = "test-reset-token";

    private static final String NEW_PASSWORD = "NewPassword123!";

    private static final String FORGOT_PASSWORD_MESSAGE =
            "If an account exists, a reset link will be sent.";

    private static final String RESET_PASSWORD_MESSAGE =
            "Password updated successfully.";


    // =====================================================
    // FORGOT PASSWORD
    // =====================================================

    @Test
    public void forgotPasswordTest() {

        ForgotPasswordRequest request =
                createForgotPasswordRequest(EMAIL);

        ResponseEntity<?> actual =
                passwordResetController.forgotPassword(request);

        assertNotNull(actual);

        assertEquals(
                HttpStatus.OK,
                actual.getStatusCode()
        );

        assertEquals(
                Map.of("message", FORGOT_PASSWORD_MESSAGE),
                actual.getBody()
        );

        verify(service, times(1))
                .forgotPassword(EMAIL);
    }


    @Test
    public void forgotPasswordUnknownEmailTest() {

        String unknownEmail = "unknown@example.com";

        ForgotPasswordRequest request =
                createForgotPasswordRequest(unknownEmail);

        ResponseEntity<?> actual =
                passwordResetController.forgotPassword(request);

        assertEquals(
                HttpStatus.OK,
                actual.getStatusCode()
        );

        assertEquals(
                Map.of("message", FORGOT_PASSWORD_MESSAGE),
                actual.getBody()
        );

        verify(service, times(1))
                .forgotPassword(unknownEmail);
    }


    @Test
    public void forgotPasswordConsistentResponseTest() {

        ForgotPasswordRequest existingRequest =
                createForgotPasswordRequest(EMAIL);

        ForgotPasswordRequest unknownRequest =
                createForgotPasswordRequest("unknown@example.com");

        ResponseEntity<?> existingResponse =
                passwordResetController.forgotPassword(
                        existingRequest
                );

        ResponseEntity<?> unknownResponse =
                passwordResetController.forgotPassword(
                        unknownRequest
                );

        assertEquals(
                existingResponse.getStatusCode(),
                unknownResponse.getStatusCode()
        );

        assertEquals(
                existingResponse.getBody(),
                unknownResponse.getBody()
        );

        verify(service).forgotPassword(EMAIL);

        verify(service).forgotPassword("unknown@example.com");
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "invalid-email"})
    public void forgotPasswordInvalidEmailTest(String email) {

        ForgotPasswordRequest request =
                createForgotPasswordRequest(email);

        doThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid email"
        )).when(service).forgotPassword(email);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetController.forgotPassword(
                        request
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid email",
                exception.getReason()
        );

        verify(service, times(1))
                .forgotPassword(email);
    }


    @Test
    public void forgotPasswordServiceExceptionTest() {

        ForgotPasswordRequest request =
                createForgotPasswordRequest(EMAIL);

        doThrow(new RuntimeException("Failed to send reset link"))
                .when(service)
                .forgotPassword(EMAIL);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetController.forgotPassword(
                        request
                )
        );

        assertEquals(
                "Failed to send reset link",
                exception.getMessage()
        );

        verify(service, times(1))
                .forgotPassword(EMAIL);
    }


    @Test
    public void forgotPasswordNullRequestTest() {

        assertThrows(
                NullPointerException.class,
                () -> passwordResetController.forgotPassword(null)
        );

        verifyNoInteractions(service);
    }


    // =====================================================
    // RESET PASSWORD
    // =====================================================

    @Test
    public void resetPasswordTest() {

        ResetPasswordRequest request =
                createResetPasswordRequest(
                        TOKEN,
                        NEW_PASSWORD
                );

        ResponseEntity<?> actual =
                passwordResetController.resetPassword(request);

        assertNotNull(actual);

        assertEquals(
                HttpStatus.OK,
                actual.getStatusCode()
        );

        assertEquals(
                Map.of("message", RESET_PASSWORD_MESSAGE),
                actual.getBody()
        );

        verify(service, times(1))
                .resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                );
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    public void resetPasswordInvalidTokenTest(String token) {

        ResetPasswordRequest request =
                createResetPasswordRequest(
                        token,
                        NEW_PASSWORD
                );

        doThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid token or password"
        )).when(service).resetPassword(
                token,
                NEW_PASSWORD
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetController.resetPassword(
                        request
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid token or password",
                exception.getReason()
        );

        verify(service, times(1))
                .resetPassword(
                        token,
                        NEW_PASSWORD
                );
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "123",
            "password",
            "12345678901"
    })
    public void resetPasswordInvalidPasswordTest(
            String newPassword
    ) {

        ResetPasswordRequest request =
                createResetPasswordRequest(
                        TOKEN,
                        newPassword
                );

        doThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid token or password"
        )).when(service).resetPassword(
                TOKEN,
                newPassword
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetController.resetPassword(
                        request
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid token or password",
                exception.getReason()
        );

        verify(service, times(1))
                .resetPassword(
                        TOKEN,
                        newPassword
                );
    }


    @Test
    public void resetPasswordExpiredTokenTest() {

        String expiredToken = "expired-token";

        ResetPasswordRequest request =
                createResetPasswordRequest(
                        expiredToken,
                        NEW_PASSWORD
                );

        doThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or expired reset link"
        )).when(service).resetPassword(
                expiredToken,
                NEW_PASSWORD
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetController.resetPassword(
                        request
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid or expired reset link",
                exception.getReason()
        );

        verify(service, times(1))
                .resetPassword(
                        expiredToken,
                        NEW_PASSWORD
                );
    }


    @Test
    public void resetPasswordMinimumLengthTest() {

        String newPassword = "123456789012";

        ResetPasswordRequest request =
                createResetPasswordRequest(
                        TOKEN,
                        newPassword
                );

        ResponseEntity<?> actual =
                passwordResetController.resetPassword(request);

        assertEquals(
                HttpStatus.OK,
                actual.getStatusCode()
        );

        assertEquals(
                Map.of("message", RESET_PASSWORD_MESSAGE),
                actual.getBody()
        );

        verify(service, times(1))
                .resetPassword(
                        TOKEN,
                        newPassword
                );
    }


    @Test
    public void resetPasswordServiceExceptionTest() {

        ResetPasswordRequest request =
                createResetPasswordRequest(
                        TOKEN,
                        NEW_PASSWORD
                );

        doThrow(new RuntimeException("Failed to update password"))
                .when(service)
                .resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetController.resetPassword(
                        request
                )
        );

        assertEquals(
                "Failed to update password",
                exception.getMessage()
        );

        verify(service, times(1))
                .resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                );
    }


    @Test
    public void resetPasswordNullRequestTest() {

        assertThrows(
                NullPointerException.class,
                () -> passwordResetController.resetPassword(null)
        );

        verifyNoInteractions(service);
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================

    private ForgotPasswordRequest createForgotPasswordRequest(
            String email
    ) {

        ForgotPasswordRequest request =
                new ForgotPasswordRequest();

        request.setEmail(email);

        return request;
    }


    private ResetPasswordRequest createResetPasswordRequest(
            String token,
            String newPassword
    ) {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken(token);
        request.setNewPassword(newPassword);

        return request;
    }
}
