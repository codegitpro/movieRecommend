package com.example.controller;

import com.example.common.Result;
import com.example.entity.Towatch;
import com.example.service.TowatchService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping("/towatch")
public class TowatchController {

    @Resource
    private TowatchService towatchService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Towatch towatch) {
        towatchService.add(towatch);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        towatchService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        towatchService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Towatch towatch) {
        towatchService.updateById(towatch);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Towatch towatch = towatchService.selectById(id);
        return Result.success(towatch);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Towatch towatch ) {
        List<Towatch> list = towatchService.selectAll(towatch);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Towatch towatch,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Towatch> page = towatchService.selectPage(towatch, pageNum, pageSize);
        return Result.success(page);
    }

}
