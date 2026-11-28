package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 *
 * @author 程序员鱼皮 / Gemini
 */
@RestController
@RequestMapping("/")
public class HelloController {

    @GetMapping("/hello")
    public BaseResponse<String> hello(@RequestParam(value = "name", defaultValue = "World") String name) {
        return ResultUtils.success("Hello, " + name + "! Spring Boot framework is running successfully.");
    }
}
