package vn.iotstar.restfulapi.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.iotstar.restfulapi.storage.IStorageService;
import vn.iotstar.restfulapi.storage.StorageException;

@RestController
@RequiredArgsConstructor
public class UploadImageController {
    private final IStorageService storage;

    @GetMapping({"/admin/categories/images/{filename}", "/admin/products/images/{filename}"})
    public ResponseEntity<Resource> image(@PathVariable("filename") String filename) {
        if (!filename.matches("[a-zA-Z0-9_-]+\\.(?i:jpg|jpeg|png|gif|webp)")) {
            return ResponseEntity.notFound().build();
        }
        try {
            return ResponseEntity.ok().contentType(MediaTypeFactory.getMediaType(filename).orElseThrow())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(storage.loadAsResource(filename));
        } catch (StorageException exception) {
            return ResponseEntity.notFound().build();
        }
    }
}
