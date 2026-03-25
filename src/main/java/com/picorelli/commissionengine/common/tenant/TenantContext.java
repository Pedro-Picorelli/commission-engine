package com.picorelli.commissionengine.common.tenant;

import java.util.UUID;

public final class TenantContext {
    private static final ThreadLocal<UUID> COMPANY_ID = new ThreadLocal<>();

    private TenantContext() {}

    public static void setCompanyId(UUID companyId) {
        COMPANY_ID.set(companyId);
    }

    public static UUID getCompanyId() {
        return COMPANY_ID.get();
    }

    public static void clear() {
        COMPANY_ID.remove();
    }
}
