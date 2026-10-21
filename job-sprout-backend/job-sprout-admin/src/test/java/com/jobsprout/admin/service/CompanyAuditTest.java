package com.jobsprout.admin.service;

import com.jobsprout.admin.mapper.AdminMapper;
import com.jobsprout.admin.mapper.NotificationBroadcastMapper;
import com.jobsprout.admin.service.impl.AdminServiceImpl;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class CompanyAuditTest {
    @Test
    void rejectionReasonIsForwardedToPersistence() {
        AdminMapper mapper = mock(AdminMapper.class);
        when(mapper.auditCompany(10L, 2, "营业执照不清晰")).thenReturn(1);
        var service = new AdminServiceImpl(mapper, mock(NotificationBroadcastMapper.class));
        service.auditCompany(10L, "reject", "营业执照不清晰");
        verify(mapper).auditCompany(10L, 2, "营业执照不清晰");
    }
}
