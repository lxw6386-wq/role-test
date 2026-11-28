package com.yupi.springbootinit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.mapper.DemoMapper;
import com.yupi.springbootinit.model.entity.Demo;
import com.yupi.springbootinit.service.DemoService;
import org.springframework.stereotype.Service;

/**
 * 示例服务实现
 *
 * @author 程序员鱼皮 / Gemini
 */
@Service
public class DemoServiceImpl extends ServiceImpl<DemoMapper, Demo> implements DemoService {

}
