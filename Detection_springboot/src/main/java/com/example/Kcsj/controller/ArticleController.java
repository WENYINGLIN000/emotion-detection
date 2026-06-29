package com.example.Kcsj.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Kcsj.common.Result;
import com.example.Kcsj.entity.Article;
import com.example.Kcsj.mapper.ArticleMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Resource
    ArticleMapper articleMapper;

    /**
     * 分页查询文章列表
     */
    @GetMapping
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(defaultValue = "") String search) {
        LambdaQueryWrapper<Article> wrapper = Wrappers.<Article>lambdaQuery();
        wrapper.orderByDesc(Article::getId);
        if (StrUtil.isNotBlank(search)) {
            wrapper.like(Article::getTitle, search);
        }
        Page<Article> articlePage = articleMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(articlePage);
    }

    /**
     * 获取所有文章
     */
    @GetMapping("/all")
    public Result<?> getAll() {
        LambdaQueryWrapper<Article> wrapper = Wrappers.<Article>lambdaQuery();
        wrapper.orderByDesc(Article::getId);
        return Result.success(articleMapper.selectList(wrapper));
    }

    /**
     * 根据ID获取文章详情
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Integer id) {
        return Result.success(articleMapper.selectById(id));
    }

    /**
     * 新增文章
     */
    @PostMapping
    public Result<?> save(@RequestBody Article article) {
        article.setCreateTime(new Date());
        articleMapper.insert(article);
        return Result.success();
    }

    /**
     * 更新文章
     */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Article article) {
        articleMapper.updateById(article);
        return Result.success();
    }

    /**
     * 删除文章
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        articleMapper.deleteById(id);
        return Result.success();
    }
}
