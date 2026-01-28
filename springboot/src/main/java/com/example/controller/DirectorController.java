package com.example.controller;

import com.example.common.Result;
import com.example.entity.Director;
import com.example.entity.Movie;
import com.example.service.DirectorService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
@RestController
@RequestMapping("/director")
public class DirectorController {

    @Resource
    private DirectorService directorService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Director director) {
        directorService.add(director);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        directorService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        directorService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Director director) {
        directorService.updateById(director);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Director director = directorService.selectById(id);
        return Result.success(director);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Director director ) {
        List<Director> list = directorService.selectAll(director);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Director director,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Director> page = directorService.selectPage(director, pageNum, pageSize);
        return Result.success(page);
    }

}
