package com.example.Kcsj.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Kcsj.common.Result;
import com.example.Kcsj.entity.Assess;
import com.example.Kcsj.mapper.AssessMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;

@RestController
@RequestMapping("/assess")
public class AssessController {
    @Resource
    AssessMapper assessMapper;

    /**
     * 获取所有用户的测评分数（管理员查看）
     */
    @GetMapping
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search) {
        LambdaQueryWrapper<Assess> wrapper = Wrappers.<Assess>lambdaQuery();
        wrapper.orderByDesc(Assess::getTime);
        if (StrUtil.isNotBlank(search)) {
            wrapper.like(Assess::getUsername, search);
        }
        Page<Assess> assessPage = assessMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(assessPage);
    }

    /**
     * 根据用户名获取测评分数
     */
    @GetMapping("/{username}")
    public Result<?> getByUsername(@PathVariable String username) {
        Assess assess = assessMapper.selectByUsername(username);
        return Result.success(assess);
    }

    /**
     * 保存测评分数
     */
    @PostMapping
    public Result<?> save(@RequestBody Assess assess) {
        assess.setTime(new Date());
        // 检查是否已有该用户的测评记录
        Assess existingAssess = assessMapper.selectByUsername(assess.getUsername());
        if (existingAssess != null) {
            // 如果已有记录，则更新
            assess.setId(existingAssess.getId());
            assessMapper.updateById(assess);
        } else {
            // 如果没有记录，则插入新记录
            assessMapper.insert(assess);
        }
        return Result.success();
    }

    /**
     * 更新测评分数
     */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Assess assess) {
        assessMapper.updateById(assess);
        return Result.success();
    }

    /**
     * 删除测评记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable int id) {
        assessMapper.deleteById(id);
        return Result.success();
    }
}
