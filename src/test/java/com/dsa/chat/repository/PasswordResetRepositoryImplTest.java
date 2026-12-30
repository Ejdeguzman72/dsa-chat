
package com.dsa.chat.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordResetRepositoryImplTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private PasswordResetRepositoryImpl passwordResetRepository;

    private static final long USER_ID = 100L;

    private static final String EMAIL = "test@gmail.com";

    private static final String TOKEN_HASH = "test-token-hash";

    private static final String ENCODED_PASSWORD = "encoded-password";

    private static final OffsetDateTime EXPIRES_AT =
            OffsetDateTime.parse("2026-12-30T12:30:00Z");


    // =====================================================
    // FIND USERS BY EMAIL
    // =====================================================

    @Test
    public void findUsersByEmailTest() {

        List<Long> expected = List.of(1L, 2L, 3L);

        when(jdbcTemplate.queryForList(
                anyString(),
                eq(Long.class),
                eq(EMAIL)
        )).thenReturn(expected);

        List<Long> actual =
                passwordResetRepository.findUsersByEmail(EMAIL);

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).queryForList(
                anyString(),
                eq(Long.class),
                eq(EMAIL)
        );
    }


    @Test
    public void findUsersByEmailNotFoundTest() {

        List<Long> expected = List.of();

        when(jdbcTemplate.queryForList(
                anyString(),
                eq(Long.class),
                eq(EMAIL)
        )).thenReturn(expected);

        List<Long> actual =
                passwordResetRepository.findUsersByEmail(EMAIL);

        assertNotNull(actual);
        assertTrue(actual.isEmpty());

        verify(jdbcTemplate, times(1)).queryForList(
                anyString(),
                eq(Long.class),
                eq(EMAIL)
        );
    }


    // =====================================================
    // CREATE PASSWORD TOKEN
    // =====================================================

    @Test
    public void createPasswordTokenTest() {

        int expected = 1;

        when(jdbcTemplate.update(
                anyString(),
                eq(USER_ID),
                eq(TOKEN_HASH),
                eq(EXPIRES_AT)
        )).thenReturn(expected);

        int actual =
                passwordResetRepository.createPasswordToken(
                        USER_ID,
                        TOKEN_HASH,
                        EXPIRES_AT
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(USER_ID),
                eq(TOKEN_HASH),
                eq(EXPIRES_AT)
        );
    }


    @Test
    public void createPasswordTokenFailedTest() {

        int expected = 0;

        when(jdbcTemplate.update(
                anyString(),
                eq(USER_ID),
                eq(TOKEN_HASH),
                eq(EXPIRES_AT)
        )).thenReturn(expected);

        int actual =
                passwordResetRepository.createPasswordToken(
                        USER_ID,
                        TOKEN_HASH,
                        EXPIRES_AT
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(USER_ID),
                eq(TOKEN_HASH),
                eq(EXPIRES_AT)
        );
    }


    // =====================================================
    // FIND USERS TO RESET PASSWORD
    // =====================================================

    @Test
    public void findUsersToResetPasswordTest() {

        List<Long> expected = List.of(USER_ID);

        when(jdbcTemplate.queryForList(
                anyString(),
                eq(Long.class),
                eq(TOKEN_HASH)
        )).thenReturn(expected);

        List<Long> actual =
                passwordResetRepository.findUsersToResetPassword(
                        TOKEN_HASH
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).queryForList(
                anyString(),
                eq(Long.class),
                eq(TOKEN_HASH)
        );
    }


    @Test
    public void findUsersToResetPasswordNotFoundTest() {

        List<Long> expected = List.of();

        when(jdbcTemplate.queryForList(
                anyString(),
                eq(Long.class),
                eq(TOKEN_HASH)
        )).thenReturn(expected);

        List<Long> actual =
                passwordResetRepository.findUsersToResetPassword(
                        TOKEN_HASH
                );

        assertNotNull(actual);
        assertTrue(actual.isEmpty());

        verify(jdbcTemplate, times(1)).queryForList(
                anyString(),
                eq(Long.class),
                eq(TOKEN_HASH)
        );
    }


    // =====================================================
    // UPDATE USER PASSWORD
    // =====================================================

    @Test
    public void updateUserPasswordTest() {

        int expected = 1;

        when(jdbcTemplate.update(
                anyString(),
                eq(ENCODED_PASSWORD),
                eq(USER_ID)
        )).thenReturn(expected);

        int actual =
                passwordResetRepository.updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(ENCODED_PASSWORD),
                eq(USER_ID)
        );
    }


    @Test
    public void updateUserPasswordFailedTest() {

        int expected = 0;

        when(jdbcTemplate.update(
                anyString(),
                eq(ENCODED_PASSWORD),
                eq(USER_ID)
        )).thenReturn(expected);

        int actual =
                passwordResetRepository.updateUserPassword(
                        ENCODED_PASSWORD,
                        USER_ID
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(ENCODED_PASSWORD),
                eq(USER_ID)
        );
    }


    // =====================================================
    // DELETE PASSWORD RESET TOKEN
    // =====================================================

    @Test
    public void deletePasswordResetTokenTest() {

        int expected = 1;

        when(jdbcTemplate.update(
                anyString(),
                eq(USER_ID)
        )).thenReturn(expected);

        int actual =
                passwordResetRepository.deletePasswordResetToken(
                        USER_ID
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(USER_ID)
        );
    }


    @Test
    public void deletePasswordResetTokenNotFoundTest() {

        int expected = 0;

        when(jdbcTemplate.update(
                anyString(),
                eq(USER_ID)
        )).thenReturn(expected);

        int actual =
                passwordResetRepository.deletePasswordResetToken(
                        USER_ID
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(USER_ID)
        );
    }
}
