
package com.dsa.chat.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordResetEmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private PasswordResetEmailService passwordResetEmailService;

    private static final String FROM_ADDRESS =
            "noreply@dsachat.com";

    private static final String FRONTEND_URL =
            "http://localhost:5500";

    private static final String EMAIL =
            "test@example.com";

    private static final String TOKEN =
            "test-reset-token";


    @BeforeEach
    public void setUp() {

        ReflectionTestUtils.setField(
                passwordResetEmailService,
                "fromAddress",
                FROM_ADDRESS
        );

        ReflectionTestUtils.setField(
                passwordResetEmailService,
                "frontendUrl",
                FRONTEND_URL
        );
    }


    // =====================================================
    // SEND RESET LINK
    // =====================================================

    @Test
    public void sendResetLinkTest() {

        passwordResetEmailService.sendResetLink(
                EMAIL,
                TOKEN
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender, times(1))
                .send(captor.capture());

        SimpleMailMessage actual = captor.getValue();

        String expectedLink =
                FRONTEND_URL +
                "/reset-password.html?token=" +
                TOKEN;

        String expectedText =
                "Click the link below to reset your password:\n\n" +
                expectedLink +
                "\n\nThis link expires in 30 minutes.";

        assertEquals(FROM_ADDRESS, actual.getFrom());

        assertArrayEquals(
                new String[]{EMAIL},
                actual.getTo()
        );

        assertEquals(
                "DSA Chat - Reset your password",
                actual.getSubject()
        );

        assertEquals(
                expectedText,
                actual.getText()
        );
    }


    // =====================================================
    // TOKEN URL ENCODING
    // =====================================================

    @Test
    public void sendResetLinkEncodedTokenTest() {

        String token = "abc+123/xyz=";

        passwordResetEmailService.sendResetLink(
                EMAIL,
                token
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender, times(1))
                .send(captor.capture());

        SimpleMailMessage actual = captor.getValue();

        String expectedLink =
                FRONTEND_URL +
                "/reset-password.html?token=" +
                "abc%2B123%2Fxyz%3D";

        assertNotNull(actual.getText());

        assertTrue(
                actual.getText().contains(expectedLink)
        );
    }


    @Test
    public void sendResetLinkTokenWithSpacesTest() {

        String token = "abc 123";

        passwordResetEmailService.sendResetLink(
                EMAIL,
                token
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender, times(1))
                .send(captor.capture());

        SimpleMailMessage actual = captor.getValue();

        assertNotNull(actual.getText());

        assertTrue(
                actual.getText().contains(
                        "/reset-password.html?token=abc+123"
                )
        );
    }


    @Test
    public void sendResetLinkUnicodeTokenTest() {

        String token = "abc\u00E9";

        passwordResetEmailService.sendResetLink(
                EMAIL,
                token
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender, times(1))
                .send(captor.capture());

        SimpleMailMessage actual = captor.getValue();

        assertNotNull(actual.getText());

        assertTrue(
                actual.getText().contains(
                        "/reset-password.html?token=abc%C3%A9"
                )
        );
    }


    // =====================================================
    // INVALID TOKEN
    // =====================================================

    @Test
    public void sendResetLinkNullTokenTest() {

        assertThrows(
                NullPointerException.class,
                () -> passwordResetEmailService.sendResetLink(
                        EMAIL,
                        null
                )
        );

        verifyNoInteractions(mailSender);
    }


    @Test
    public void sendResetLinkEmptyTokenTest() {

        passwordResetEmailService.sendResetLink(
                EMAIL,
                ""
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender, times(1))
                .send(captor.capture());

        SimpleMailMessage actual = captor.getValue();

        assertNotNull(actual.getText());

        assertTrue(
                actual.getText().contains(
                        "/reset-password.html?token=\n\n"
                )
        );
    }


    // =====================================================
    // MAIL SENDER EXCEPTION
    // =====================================================

    @Test
    public void sendResetLinkMailExceptionTest() {

        doThrow(new MailSendException("Failed to send email"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        MailSendException exception = assertThrows(
                MailSendException.class,
                () -> passwordResetEmailService.sendResetLink(
                        EMAIL,
                        TOKEN
                )
        );

        assertEquals(
                "Failed to send email",
                exception.getMessage()
        );

        verify(mailSender, times(1))
                .send(any(SimpleMailMessage.class));
    }

}
