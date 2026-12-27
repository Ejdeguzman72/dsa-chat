package com.dsa.chat.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordRepositoryImplTest {
    @Mock
    private JdbcTemplate jdbcTemplate;
    @InjectMocks
    private PasswordResetRepositoryImpl passwordResetRepository;

    @Test
    public void findUsersByEmailTest() {

        List<Long> expected = List.of(1L, 2L, 3L);

        when(jdbcTemplate.queryForList(
                anyString(),
                eq(Long.class),
                anyString()
        )).thenReturn(expected);

        List<Long> actual =
                passwordResetRepository.findUsersByEmail("test@gmail.com");

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).queryForList(
                anyString(),
                eq(Long.class),
                eq("test@gmail.com")
        );

    }

    @Test
    public void createPasswordTokenTest() {
        int expected = 1000;

        long userId = 100;
        String tokenHash = anyString();
        OffsetDateTime expiresAt = OffsetDateTime.now();

        when(jdbcTemplate.update(anyString(),eq(userId),eq(tokenHash),eq(expiresAt))).thenReturn(expected);

        int result = passwordResetRepository.createPasswordToken(userId,tokenHash,expiresAt);

        assertEquals(expected,result);
    }

    @Test
    public void findUsersToResetPasswordTest() {
        List<Long> expected = new ArrayList<>();

        String tokenHash = anyString();

        when(jdbcTemplate.queryForList(anyString(),eq(Long.class),eq(tokenHash))).thenReturn(expected);

        List<Long> result = passwordResetRepository.findUsersToResetPassword(tokenHash);

        assertEquals(expected,result);
    }

    @Test
    public void updateUserPasswordTest() {
        int expected = 1;

        String encodedPassword = anyString();
        long userId = 1000;

        when(jdbcTemplate.update(anyString(),eq(encodedPassword),eq(userId))).thenReturn(expected);

        int result = passwordResetRepository.updateUserPassword(
                encodedPassword,userId
        );


        assertEquals(expected,result);
    }

    @Test
    public void deletePasswordResetTokenTest() {
        int expected = 1;

        when(jdbcTemplate.update(anyString(),eq(anyLong()))).thenReturn(expected);

        int result = passwordResetRepository.deletePasswordResetToken(anyLong());

        assertEquals(expected,result);
    }
}
