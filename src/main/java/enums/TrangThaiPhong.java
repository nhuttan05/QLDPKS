package enums;

public enum TrangThaiPhong {
    TRONG("Trống"),
    DANG_SU_DUNG("Đang sử dụng"),
    DANG_DON_DEP("Đang dọn dẹp"),
    BAO_TRI("Bảo trì"),
    DA_DAT_TRUOC("Đã đặt trước");

    private final String description;

    TrangThaiPhong(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
