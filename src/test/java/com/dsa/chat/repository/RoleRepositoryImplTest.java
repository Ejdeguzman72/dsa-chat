package com.dsa.chat.repository;

import com.dsa.chat.domain.Role;
import com.dsa.chat.domain.RoleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RoleRepositoryImplTest {
    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private RoleMapper roleMapper;
    @InjectMocks
    private RoleRepositoryImpl roleRepository;

    @Test
    public void searchRoleById() {
        Role expected = new Role();

        expected.setId(Long.valueOf(1000));

        when(jdbcTemplate.queryForObject(anyString(),eq(roleMapper),eq(1000L))).thenReturn(expected);

        Role result = roleRepository.searchRoleById(1000);

        assertEquals(expected,result);
    }
}
