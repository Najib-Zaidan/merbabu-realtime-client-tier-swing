package api;

import java.util.Map;

/** Error dari application-tier (validasi gagal, tidak ditemukan) atau gagal terhubung. */
public class ApiError extends Exception {

    private final int status;
    private final Map<String, String> errors;

    public ApiError(int status, String message, Map<String, String> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    /** Kode HTTP; 0 jika server tidak dapat dihubungi. */
    public int getStatus() { return status; }

    /** Pesan per field (kosong jika tidak ada). */
    public Map<String, String> getErrors() { return errors; }
}
