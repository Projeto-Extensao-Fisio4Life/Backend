package projeto.fisio4life.fenix.Enum;

public enum StatusServicoContratadoEnum {

    EM_ANDAMENTO("EM ANDAMENTO"),
    CONCLUIDO("CONCLUIDO"),
    CANCELADO("CANCELADO");

    private final String status;

    StatusServicoContratadoEnum(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public static StatusServicoContratadoEnum fromString(String value) {
        if (value == null) return null;
        String v = value.trim();
        // Accept either the enum name or the display status
        for (StatusServicoContratadoEnum s : values()) {
            if (s.name().equalsIgnoreCase(v) || s.status.equalsIgnoreCase(v)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown StatusServicoContratadoEnum: " + value);
    }

}

