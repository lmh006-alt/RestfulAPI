package vn.iotstar.restfulapi.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import vn.iotstar.restfulapi.model.Response;
import vn.iotstar.restfulapi.storage.StorageException;

@RestControllerAdvice
public class CrudApiErrors {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Response> status(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(new Response(false, exception.getReason(), null));
    }

    @ExceptionHandler(StorageException.class)
    ResponseEntity<Response> invalidImage(StorageException exception) {
        if (exception.getCause() != null) {
            return ResponseEntity.internalServerError().body(new Response(false, "Không thể lưu ảnh.", null));
        }
        return ResponseEntity.badRequest().body(new Response(false, exception.getMessage(), null));
    }

    @ExceptionHandler(BindException.class)
    ResponseEntity<Response> invalidForm(BindException exception) {
        return ResponseEntity.badRequest().body(new Response(false, "Thông tin sản phẩm không hợp lệ.", null));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Response> tooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new Response(false, "Dung lượng gửi vượt quá 10 MB.", null));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Response> conflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new Response(false, "Không thể thay đổi bản ghi do ràng buộc dữ liệu.", null));
    }
}
