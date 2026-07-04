package com.manqushcoin.manqush.entity;

public enum TypeAction {
    USER_LOGIN,
    USER_LOGOUT,
    USER_CREATE,
    USER_UPDATE,
    USER_DELETE,
    PASSWORD_CHANGE,
    ROLE_UPDATE,

    // --- Transactions ---
    CREATE_TRANSACTION,
    APPROVE_TRANSACTION,
    REJECT_TRANSACTION,
    CANCEL_TRANSACTION,
    UPDATE_TRANSACTION,
    REFUND_TRANSACTION,

    // --- Réserves / Assets ---
    CREATE_RESERVE,
    UPDATE_RESERVE,
    DELETE_RESERVE,
    ADJUST_RESERVE_RATIO,

    // --- Conformité / Sécurité ---
    KYC_VERIFICATION,
    AML_CHECK,
    POLICY_UPDATE,
    DATA_EXPORT,
    DATA_ACCESS,
    COMPLIANCE_REVIEW,

    // --- Système / Administration ---
    SYSTEM_MAINTENANCE,
    SYSTEM_UPDATE,
    BACKUP_CREATED,
    BACKUP_RESTORED,
    CONFIGURATION_CHANGE,
    API_KEY_GENERATED,
    API_KEY,
    
    
    WITHDRAW,
    DEPOSIT;

    /**
     * Permet d'obtenir une version lisible du nom de l'action.
     */
    public  String getDisplayName() {
        String name = this.name().toLowerCase().replace("_", " ");
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
