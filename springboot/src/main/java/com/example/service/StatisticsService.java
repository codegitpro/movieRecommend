package com.example.service;

import com.example.dto.DirectorMovieCountDTO;
import com.example.dto.MovieScoreDistributionDTO;
import com.example.dto.MovieTypeRatioDTO;
import com.example.dto.YearMovieCountDTO;
import com.example.mapper.StatisticsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Ynw
 * @Date: 2026/01/26/20:23
 * @Description:
 */
@Service
public class StatisticsService {
    @Autowired
    private StatisticsMapper statisticsMapper;


    public List<DirectorMovieCountDTO> getDirectorMovieCount() {
        return statisticsMapper.getDirectorMovieCount();
    }


    public List<YearMovieCountDTO> getYearMovieCount() {
        return statisticsMapper.getYearMovieCount();
    }


    public List<MovieScoreDistributionDTO> getMovieScoreDistribution() {
        return statisticsMapper.getMovieScoreDistribution();
    }


    public List<MovieTypeRatioDTO> getMovieTypeRatio() {
        return statisticsMapper.getMovieTypeRatio();
    }
}
