package com.zoujiangping.t3a.system.controller;

import com.zoujiangping.t3a.system.service.IScrewDocService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Tag(name = "数据库文档生成")
@RestController
@RequestMapping("/screw")
public class ScrewDocController {

    private final IScrewDocService screwDocService;
     ScrewDocController(IScrewDocService screwDocService) {
        this.screwDocService = screwDocService;
    }

    @Operation(summary = "生成数据库文档（HTML）")
    @PostMapping("/doc")
    public ResponseEntity<String> generateAndShowDoc() throws IOException {
            // 1. 生成文档（确保生成到固定路径）
            Path htmlPath = screwDocService.generateDoc();

            // 2. 读取生成的 HTML 文件内容
            String htmlContent = Files.readString(htmlPath, StandardCharsets.UTF_8);

            // 3. 返回 HTML 内容，设置 Content-Type 为 text/html
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(htmlContent);
    }
}