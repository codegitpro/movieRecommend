package com.example.controller;


import com.example.common.Result;
import com.example.dto.DirectorMovieCountDTO;
import com.example.dto.MovieScoreDistributionDTO;
import com.example.dto.MovieTypeRatioDTO;
import com.example.dto.YearMovieCountDTO;
import com.example.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 统计数据接口控制器
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    /**
     * 获取前十导演电影数量统计
     */
    @GetMapping("/getDirectorMovieCount")
    public Result getDirectorMovieCount() {
        List<DirectorMovieCountDTO> directorMovieCount = statisticsService.getDirectorMovieCount();
        return Result.success(directorMovieCount);
    }

    /**
     * 获取年度电影数量统计
     */
    @GetMapping("/getYearMovieCount")
    public Result getYearMovieCount() {
        List<YearMovieCountDTO> yearMovieCount = statisticsService.getYearMovieCount();
        return Result.success(yearMovieCount);
    }

    /**
     * 获取电影评分分布
     */
    @GetMapping("/getMovieScoreDistribution")
    public Result getMovieScoreDistribution() {
        List<MovieScoreDistributionDTO> movieScoreDistribution = statisticsService.getMovieScoreDistribution();
        return Result.success(movieScoreDistribution);
    }

    /**
     * 获取电影分类占比
     */
    @GetMapping("/getMovieTypeRatio")
    public Result getMovieTypeRatio() {
        List<MovieTypeRatioDTO> movieTypeRatio = statisticsService.getMovieTypeRatio();
        return Result.success(movieTypeRatio);
    }
}
