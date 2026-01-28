package com.example.mapper;

import com.example.dto.DirectorMovieCountDTO;
import com.example.dto.MovieScoreDistributionDTO;
import com.example.dto.MovieTypeRatioDTO;
import com.example.dto.YearMovieCountDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: Ynw
 * @Date: 2026/01/26/20:21
 * @Description:
 */
public interface StatisticsMapper {
    /**
     * 获取前十导演的电影数量
     */

    List<DirectorMovieCountDTO> getDirectorMovieCount();

    /**
     * 获取年度电影数量统计
     * 假设movie表有release_year字段存储上映年份
     */

    List<YearMovieCountDTO> getYearMovieCount();

    /**
     * 获取电影评分分布（按1-5分统计占比）
     */

    List<MovieScoreDistributionDTO> getMovieScoreDistribution();

    /**
     * 获取电影分类占比
     */

    List<MovieTypeRatioDTO> getMovieTypeRatio();
}
