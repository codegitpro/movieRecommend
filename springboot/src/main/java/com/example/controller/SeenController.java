package com.example.controller;

import com.example.common.Result;
import com.example.entity.Seen;
import com.example.service.SeenService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping("/seen")
public class SeenController {

    @Resource
    private SeenService seenService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Seen seen) {
        seenService.add(seen);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        seenService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        seenService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Seen seen) {
        seenService.updateById(seen);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Seen seen = seenService.selectById(id);
        return Result.success(seen);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Seen seen ) {
        List<Seen> list = seenService.selectAll(seen);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Seen seen,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Seen> page = seenService.selectPage(seen, pageNum, pageSize);
        return Result.success(page);
    }

}
