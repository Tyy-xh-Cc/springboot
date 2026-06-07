package com.zoujiangping.t3a.auth.controller;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.zoujiangping.t3a.common.constant.BizConstant;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/captcha2")
@Tag(name = "验证码管理")
@RequiredArgsConstructor
public class AuthCaptchaController {

    private final CaptchaService captchaService;

    /**
     * 1. 获取验证码（带 XSS 防护）
     */
    @GetMapping("/get")
    @Operation(summary = "获取验证码")
    public ApiResponse<ResponseModel> getCaptcha() {
        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaType(BizConstant.CAPTCHA_TYPE);
        ResponseModel response = captchaService.get(vo);

        // 简单粗暴：直接清理 wordList
        cleanWordList(response);

        return ApiResponse.success(response);
    }

    /**
     * 2. 核对验证码
     */
    @PostMapping("/check")
    @Operation(summary = "核对验证码")
    public ApiResponse<ResponseModel> checkCaptcha(@RequestBody CaptchaVO captchaVO) {
        ResponseModel rm = captchaService.check(captchaVO);
        return ApiResponse.success(rm);
    }

    /**
     * 清理 wordList（超简单版）
     */
    @SuppressWarnings("unchecked")
    private void cleanWordList(ResponseModel response) {
        if (response == null || response.getRepData() == null) {
            return;
        }

        Object repData = response.getRepData();

        // repData 是 Map（99% 的情况）
        if (repData instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) repData;
            Object wordListObj = map.get("wordList");

            if (wordListObj instanceof List) {
                List<String> safeWords = ((List<String>) wordListObj).stream()
                        .map(this::cleanXss)
                        .collect(Collectors.toList());
                map.put("wordList", safeWords);
            }
        }
    }

    private static final Pattern XSS_PATTERN = Pattern.compile("[<>\"']");

    // 轻量级 XSS 清理，性能更好
    private String cleanXss(String input) {
        if (input == null) return null;
        return XSS_PATTERN.matcher(input).replaceAll(m -> {
            switch (m.group()) {
                case "<": return "&lt;";
                case ">": return "&gt;";
                case "\"": return "&quot;";
                case "'": return "&#39;";
                default: return m.group();
            }
        });
    }
}
