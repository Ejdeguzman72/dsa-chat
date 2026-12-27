
package com.dsa.chat.service;

import com.dsa.chat.config.ResetTokenUtil;
import com.dsa.chat.repository.PasswordResetRepositoryImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@ExtendWith(MockitoExtension.class)
public class PasswordResetServiceTest {

    @Mock
    private PasswordResetRepositoryImpl passwordResetRepository;

    @Mock
    private PasswordResetEmailService passwordResetEmailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordResetService passwordResetService;

    private static final long USER_ID = 1L;

    private static final String EMAIL = "test@example.com";

    private static final String TOKEN = "test-reset-token";

    private static final String NEW_PASSWORD = "NewPassword123!";

    private static final String ENCODED_PASSWORD = "encoded-password";


    // =====================================================
    // FORGOT PASSWORD
    // =====================================================

    @Test
    public void forgotPasswordTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenReturn(List.of(USER_ID));

        OffsetDateTime before = OffsetDateTime.now();

        passwordResetService.forgotPassword(EMAIL);

        OffsetDateTime after = OffsetDateTime.now();

        ArgumentCaptor<String> tokenCaptor =
                ArgumentCaptor.forClass(String.class);

        ArgumentCaptor<String> tokenHashCaptor =
                ArgumentCaptor.forClass(String.class);

        ArgumentCaptor<OffsetDateTime> expirationCaptor =
                ArgumentCaptor.forClass(OffsetDateTime.class);

        verify(passwordResetRepository, times(1))
                .findUsersByEmail(EMAIL);

        verify(passwordResetRepository, times(1))
                .deletePasswordResetToken(USER_ID);

        verify(passwordResetRepository, times(1))
                .createPasswordToken(
                        eq(USER_ID),
                        tokenHashCaptor.capture(),
                        expirationCaptor.capture()
                );

        verify(passwordResetEmailService, times(1))
                .sendResetLink(
                        eq(EMAIL),
                        tokenCaptor.capture()
                );

        String actualToken = tokenCaptor.getValue();

        String actualTokenHash = tokenHashCaptor.getValue();

        OffsetDateTime actualExpiration =
                expirationCaptor.getValue();

        assertNotNull(actualToken);
        assertFalse(actualToken.isBlank());

        assertEquals(
                ResetTokenUtil.hashToken(actualToken),
                actualTokenHash
        );

        assertNotEquals(actualToken, actualTokenHash);

        assertFalse(
                actualExpiration.isBefore(
                        before.plusMinutes(30)
                )
        );

        assertFalse(
                actualExpiration.isAfter(
                        after.plusMinutes(30)
                )
        );

        verifyNoInteractions(passwordEncoder);
    }


    @Test
    public void forgotPasswordUserNotFoundTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenReturn(List.of());

        assertDoesNotThrow(
                () -> passwordResetService.forgotPassword(EMAIL)
        );

        verify(passwordResetRepository, times(1))
                .findUsersByEmail(EMAIL);

        verifyNoMoreInteractions(passwordResetRepository);

        verifyNoInteractions(
                passwordResetEmailService,
                passwordEncoder
        );
    }


    @Test
    public void forgotPasswordMultipleUsersTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenReturn(List.of(1L, 2L, 3L));

        passwordResetService.forgotPassword(EMAIL);

        verify(passwordResetRepository, times(1))
                .deletePasswordResetToken(1L);

        verify(passwordResetRepository, times(1))
                .createPasswordToken(
                        eq(1L),
                        anyString(),
                        any(OffsetDateTime.class)
                );

        verify(passwordResetRepository, never())
                .deletePasswordResetToken(2L);

        verify(passwordResetRepository, never())
                .deletePasswordResetToken(3L);

        verify(passwordResetEmailService, times(1))
                .sendResetLink(eq(EMAIL), anyString());
    }


    @Test
    public void forgotPasswordOperationOrderTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenReturn(List.of(USER_ID));

        passwordResetService.forgotPassword(EMAIL);

        InOrder inOrder = inOrder(
                passwordResetRepository,
                passwordResetEmailService
        );

        inOrder.verify(passwordResetRepository)
                .findUsersByEmail(EMAIL);

        inOrder.verify(passwordResetRepository)
                .deletePasswordResetToken(USER_ID);

        inOrder.verify(passwordResetRepository)
                .createPasswordToken(
                        eq(USER_ID),
                        anyString(),
                        any(OffsetDateTime.class)
                );

        inOrder.verify(passwordResetEmailService)
                .sendResetLink(
                        eq(EMAIL),
                        anyString()
                );
    }


    @Test
    public void forgotPasswordRepositoryExceptionTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenThrow(
                        new RuntimeException("Database error")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.forgotPassword(EMAIL)
        );

        assertEquals(
                "Database error",
                exception.getMessage()
        );

        verifyNoInteractions(
                passwordResetEmailService,
                passwordEncoder
        );
    }


    @Test
    public void forgotPasswordCreateTokenFailedTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenReturn(List.of(USER_ID));

        doThrow(new RuntimeException("Failed to create token"))
                .when(passwordResetRepository)
                .createPasswordToken(
                        eq(USER_ID),
                        anyString(),
                        any(OffsetDateTime.class)
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.forgotPassword(EMAIL)
        );

        assertEquals(
                "Failed to create token",
                exception.getMessage()
        );

        verifyNoInteractions(passwordResetEmailService);
    }


    @Test
    public void forgotPasswordEmailExceptionTest() {

        when(passwordResetRepository.findUsersByEmail(EMAIL))
                .thenReturn(List.of(USER_ID));

        doThrow(new RuntimeException("Failed to send email"))
                .when(passwordResetEmailService)
                .sendResetLink(
                        eq(EMAIL),
                        anyString()
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.forgotPassword(EMAIL)
        );

        assertEquals(
                "Failed to send email",
                exception.getMessage()
        );

        verify(passwordResetRepository)
                .createPasswordToken(
                        eq(USER_ID),
                        anyString(),
                        any(OffsetDateTime.class)
                );
    }


    // =====================================================
    // RESET PASSWORD
    // =====================================================

    @Test
    public void resetPasswordTest() {

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of(USER_ID));

        when(passwordEncoder.encode(NEW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        passwordResetService.resetPassword(
                TOKEN,
                NEW_PASSWORD
        );

        verify(passwordResetRepository, times(1))
                .findUsersToResetPassword(tokenHash);

        verify(passwordEncoder, times(1))
                .encode(NEW_PASSWORD);

        verify(passwordResetRepository, times(1))
                .updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        verify(passwordResetRepository, times(1))
                .deletePasswordResetToken(USER_ID);

        verifyNoInteractions(passwordResetEmailService);
    }


    @Test
    public void resetPasswordOperationOrderTest() {

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of(USER_ID));

        when(passwordEncoder.encode(NEW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        passwordResetService.resetPassword(
                TOKEN,
                NEW_PASSWORD
        );

        InOrder inOrder = inOrder(
                passwordResetRepository,
                passwordEncoder
        );

        inOrder.verify(passwordResetRepository)
                .findUsersToResetPassword(tokenHash);

        inOrder.verify(passwordEncoder)
                .encode(NEW_PASSWORD);

        inOrder.verify(passwordResetRepository)
                .updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        inOrder.verify(passwordResetRepository)
                .deletePasswordResetToken(USER_ID);
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    public void resetPasswordInvalidTokenTest(String token) {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(
                        token,
                        NEW_PASSWORD
                )
        );

        assertEquals(
                BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid token or password",
                exception.getReason()
        );

        verifyNoInteractions(
                passwordResetRepository,
                passwordResetEmailService,
                passwordEncoder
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

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(
                        TOKEN,
                        newPassword
                )
        );

        assertEquals(
                BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid token or password",
                exception.getReason()
        );

        verifyNoInteractions(
                passwordResetRepository,
                passwordResetEmailService,
                passwordEncoder
        );
    }


    @Test
    public void resetPasswordMinimumLengthTest() {

        String newPassword = "123456789012";

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of(USER_ID));

        when(passwordEncoder.encode(newPassword))
                .thenReturn(ENCODED_PASSWORD);

        assertDoesNotThrow(
                () -> passwordResetService.resetPassword(
                        TOKEN,
                        newPassword
                )
        );

        verify(passwordEncoder, times(1))
                .encode(newPassword);

        verify(passwordResetRepository, times(1))
                .updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        verify(passwordResetRepository, times(1))
                .deletePasswordResetToken(USER_ID);
    }


    @Test
    public void resetPasswordInvalidOrExpiredTokenTest() {

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                )
        );

        assertEquals(
                BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid or expired reset link",
                exception.getReason()
        );

        verify(passwordResetRepository, times(1))
                .findUsersToResetPassword(tokenHash);

        verifyNoMoreInteractions(passwordResetRepository);

        verifyNoInteractions(
                passwordEncoder,
                passwordResetEmailService
        );
    }


    @Test
    public void resetPasswordEncoderExceptionTest() {

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of(USER_ID));

        when(passwordEncoder.encode(NEW_PASSWORD))
                .thenThrow(
                        new RuntimeException("Encoding failed")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                )
        );

        assertEquals(
                "Encoding failed",
                exception.getMessage()
        );

        verify(passwordResetRepository, never())
                .updateUserPassword(
                        anyString(),
                        anyLong()
                );

        verify(passwordResetRepository, never())
                .deletePasswordResetToken(anyLong());
    }


    @Test
    public void resetPasswordUpdateFailedTest() {

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of(USER_ID));

        when(passwordEncoder.encode(NEW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        doThrow(new RuntimeException("Password update failed"))
                .when(passwordResetRepository)
                .updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                )
        );

        assertEquals(
                "Password update failed",
                exception.getMessage()
        );

        verify(passwordResetRepository, never())
                .deletePasswordResetToken(USER_ID);
    }


    @Test
    public void resetPasswordTokenReuseTest() {

        String tokenHash = ResetTokenUtil.hashToken(TOKEN);

        when(passwordResetRepository.findUsersToResetPassword(
                tokenHash
        )).thenReturn(List.of(USER_ID))
          .thenReturn(List.of());

        when(passwordEncoder.encode(NEW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        // First attempt succeeds.
        passwordResetService.resetPassword(
                TOKEN,
                NEW_PASSWORD
        );

        // Second attempt fails.
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(
                        TOKEN,
                        NEW_PASSWORD
                )
        );

        assertEquals(
                BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid or expired reset link",
                exception.getReason()
        );

        verify(passwordEncoder, times(1))
                .encode(NEW_PASSWORD);

        verify(passwordResetRepository, times(1))
                .updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        verify(passwordResetRepository, times(1))
                .deletePasswordResetToken(USER_ID);

        verify(passwordResetRepository, times(2))
                .findUsersToResetPassword(tokenHash);
    }

}
