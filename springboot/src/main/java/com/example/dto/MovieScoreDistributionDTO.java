package com.example.dto;

/**
 * @Author: Ynw
 * @Date: 2026/01/26/20:17
 * @Description:
 */
public class MovieScoreDistributionDTO {
    private Integer score;  // 评分（1-5）
    private Integer ratio;  // 占比（百分比）

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getRatio() {
        return ratio;
    }

    public void setRatio(Integer ratio) {
        this.ratio = ratio;
    }
}
