package enums;

public enum TrangThaiNhanVien {
    DANG_LAM_VIEC("Đang làm việc"),
    DA_NGHI("Đã nghỉ");

    private final String displayName;

    TrangThaiNhanVien(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}