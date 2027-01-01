package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.sql.SQLException;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> asetTidakDitemukan(AsetTidakDitemukanException e) {
        return kesalahan(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> asetSudahAda(AsetSudahAdaException e) {
        return kesalahan(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<KesalahanApi> peminjamanTidakDitemukan(NoSuchElementException e) {
        return kesalahan(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler({ PeminjamanBentrokException.class, KuotaHabisException.class })
    public ResponseEntity<KesalahanApi> konflikPeminjaman(RuntimeException e) {
        return kesalahan(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(StatusTidakSahException.class)
    public ResponseEntity<KesalahanApi> statusTidakSah(StatusTidakSahException e) {
        return kesalahan(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> aturanDilanggar(IllegalArgumentException e) {
        return kesalahan(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> dataAksesGagal(DataAksesException e) {
        if (e.getCause() instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
            return kesalahan(HttpStatus.CONFLICT, "Data dengan kunci yang sama sudah ada", Map.of());
        }
        return kesalahan(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<KesalahanApi> parameterTidakValid(MethodArgumentTypeMismatchException e) {
        return kesalahan(HttpStatus.BAD_REQUEST, "Parameter " + e.getName() + " tidak valid", Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (pesanLama, pesanBaru) -> pesanLama));
        return kesalahan(HttpStatus.BAD_REQUEST, "Data tidak valid", kesalahan);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<KesalahanApi> jsonTidakValid(HttpMessageNotReadableException e) {
        return kesalahan(HttpStatus.BAD_REQUEST, "Permintaan JSON tidak valid", Map.of());
    }

    private ResponseEntity<KesalahanApi> kesalahan(
            HttpStatus status, String pesan, Map<String, String> daftarKesalahan) {
        KesalahanApi body = new KesalahanApi(status.value(), pesan, daftarKesalahan);
        return ResponseEntity.status(status).body(body);
    }
}
