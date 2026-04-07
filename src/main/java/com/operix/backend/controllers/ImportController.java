package com.operix.backend.controllers;

import com.operix.backend.services.ExcelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private static final String XLSX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final ExcelService excelService;

    public ImportController(ExcelService excelService) {
        this.excelService = excelService;
    }

    @PostMapping("/excel")
    public ResponseEntity<List<Map<String, String>>> importExcel(
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is empty.");
        }

        String contentType = file.getContentType();
        if (!XLSX_CONTENT_TYPE.equals(contentType)
                && !MediaType.APPLICATION_OCTET_STREAM_VALUE.equals(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only .xlsx files are supported. Received: " + contentType);
        }

        List<Map<String, String>> data = excelService.parseExcel(file);
        return ResponseEntity.ok(data);
    }
}
