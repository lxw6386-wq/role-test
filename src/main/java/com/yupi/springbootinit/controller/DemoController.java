package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.entity.Demo;
import com.yupi.springbootinit.service.DemoService;
import java.util.List;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 示例接口
 *
 * @author 程序员鱼皮 / Gemini
 */
@RestController
@RequestMapping("/demo")
public class DemoController {

    @Resource
    private DemoService demoService;

    /**
     * 获取所有示例列表
     *
     * @return
     */
    @GetMapping("/list")
    public BaseResponse<List<Demo>> listDemo() {
        List<Demo> list = demoService.list();
        return ResultUtils.success(list);
    }

    /**
     * 根据 id 删除数据（支持浏览器直接 GET 访问删除）
     *
     * @param id
     * @return
     */
    @GetMapping("/delete")
    public BaseResponse<Boolean> deleteDemo(@RequestParam("id") Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "id 不能为空");
        }
        boolean result = demoService.removeById(id);
        return ResultUtils.success(result);
    }
}
