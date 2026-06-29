package com.example.Kcsj.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Kcsj.common.Result;
import com.example.Kcsj.entity.Appointment;
import com.example.Kcsj.mapper.AppointmentMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {
    @Resource
    AppointmentMapper appointmentMapper;

    /**
     * 分页查询预约列表
     */
    @GetMapping
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(defaultValue = "") String search) {
        LambdaQueryWrapper<Appointment> wrapper = Wrappers.<Appointment>lambdaQuery();
        wrapper.orderByDesc(Appointment::getId);
        if (StrUtil.isNotBlank(search)) {
            wrapper.and(w -> w.like(Appointment::getName, search)
                    .or().like(Appointment::getUsername, search)
                    .or().like(Appointment::getPhone, search));
        }
        Page<Appointment> appointmentPage = appointmentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(appointmentPage);
    }

    /**
     * 获取当前用户的所有预约
     */
    @GetMapping("/user/{username}")
    public Result<?> getUserAppointments(@PathVariable String username) {
        LambdaQueryWrapper<Appointment> wrapper = Wrappers.<Appointment>lambdaQuery();
        wrapper.eq(Appointment::getUsername, username);
        wrapper.orderByDesc(Appointment::getCreateTime);
        return Result.success(appointmentMapper.selectList(wrapper));
    }

    /**
     * 根据ID获取预约详情
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Integer id) {
        return Result.success(appointmentMapper.selectById(id));
    }

    /**
     * 新增预约
     */
    @PostMapping
    public Result<?> save(@RequestBody Appointment appointment) {
        appointment.setCreateTime(new Date());
        appointment.setStatus("pending");
        appointmentMapper.insert(appointment);
        return Result.success();
    }

    /**
     * 更新预约
     */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Appointment appointment) {
        appointment.setUpdateTime(new Date());
        appointmentMapper.updateById(appointment);
        return Result.success();
    }

    /**
     * 更新预约状态
     */
    @PostMapping("/status")
    public Result<?> updateStatus(@RequestBody Appointment appointment) {
        appointment.setUpdateTime(new Date());
        appointmentMapper.updateById(appointment);
        return Result.success();
    }

    /**
     * 取消预约
     */
    @PostMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Integer id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment != null) {
            appointment.setStatus("cancelled");
            appointment.setUpdateTime(new Date());
            appointmentMapper.updateById(appointment);
        }
        return Result.success();
    }

    /**
     * 删除预约
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        appointmentMapper.deleteById(id);
        return Result.success();
    }
}
