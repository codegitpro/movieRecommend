package com.example.controller;

import com.example.common.Result;
import com.example.entity.Movie;
import com.example.service.MovieService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公告信息表前端操作接口
 **/
@RestController
@RequestMapping("/movie")
public class MovieController {

    @Resource
    private MovieService movieService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Movie movie) {
        movieService.add(movie);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        movieService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        movieService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Movie movie) {
        movieService.updateById(movie);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id) {
        Movie movie = movieService.selectById(id);
        return Result.success(movie);
    }
    @GetMapping("/selectByName")
    public Result selectByName(@RequestParam String name) {
        List<Movie> list = movieService.selectByName(name);
        return Result.success(list);
    }
/** 查询当前热映top15 */
    @GetMapping("/selectTop15")
    public Result selectTop15() {
        List<Movie> list = movieService.selectTop15();
        return Result.success(list);
    }
    @GetMapping("/selectRankTop15")
    public Result selectRankTop15() {
        List<Movie> list = movieService.selectRankTop15();
        return Result.success(list);
    }

    @GetMapping("/selectByTypeId")
    public Result selectByTypeId(@RequestParam Integer id) {
        List<Movie> list = movieService.selectByTypeId(id);
        return Result.success(list);
    }
    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Movie movie ) {
        List<Movie> list = movieService.selectAll(movie);
        return Result.success(list);
    }

    @GetMapping("/selectByDirectorId")
    public Result selectByDirectorId(@RequestParam Integer id) {
        List<Movie> list = movieService.selectByDirectorId(id);
        return Result.success(list);
    }

   @GetMapping("/selectByDRank")
   public Result selectByDRank(@RequestParam Integer id){
        List<Movie> list= movieService.selectByDRank(id);
        return Result.success(list);
   }

   @GetMapping("/selectPercentage")
   public Result selectPercentage(@RequestParam Integer typeId,@RequestParam float score){
        float percentage=movieService.calculatePercentageHigherThan(typeId,score);
        return Result.success(percentage);
   }

    @GetMapping("/recommend")
    public Result recommend() {
        List<Movie> list = movieService.recommend();
        return Result.success(list);
    }



    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Movie movie,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Movie> page = movieService.selectPage(movie, pageNum, pageSize);
        return Result.success(page);
    }

}
