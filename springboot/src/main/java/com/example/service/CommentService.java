package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Comment;
import com.example.entity.Movie;
import com.example.exception.CustomException;
import com.example.mapper.CommentMapper;
import com.example.mapper.MovieMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 收藏夹业务处理
 **/
@Service
public class CommentService {

    @Resource
    private CommentMapper commentMapper;
    @Resource
    private MovieMapper movieMapper;

    /**
     * 新增
     */
    public void add(Comment comment) {
        comment.setTime(DateUtil.now());
        commentMapper.insert(comment);
        Movie movie = movieMapper.selectById(comment.getMovieId());
        // 更新电影的总评分和数量
        int oldSum = movie.getSum();
        int newSum = oldSum + comment.getRating(); // 累加新的评分到总评分中
        int oldNumber = movie.getNumber();
        int newNumber = oldNumber + 1; // 新的数量

        // 如果需要计算平均分（这里假设为double类型，以保留精度）
       float averageRating = (float) newSum / newNumber; // 计算平均分，注意这里会得到double类型的结果

        // 更新电影的sum和number
        movie.setSum(newSum);
        movie.setNumber(newNumber);
        movie.setScore(averageRating); // 注意：这会丢失精度，因为setScore可能只接受int或float类型

        movieMapper. updateById(movie);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        commentMapper.deleteById(id);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            commentMapper.deleteById(id);
        }
    }

    /**
     * 修改
     */
    public void updateById(Comment comment) {
        commentMapper.updateById(comment);
    }

    /**
     * 根据ID查询
     */
    public Comment selectById(Integer id) {
        return commentMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Comment> selectAll(Comment comment) {
        return commentMapper.selectAll(comment);
    }

    /**
     * 分页查询
     */
    public PageInfo<Comment> selectPage(Comment comment, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.USER.name().equals(currentUser.getRole())) {
            comment.setUserId(currentUser.getId());
        }
        if (RoleEnum.DIRECTOR.name().equals(currentUser.getRole())) {
            comment.setDirectorId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = commentMapper.selectAll(comment);
        return PageInfo.of(list);
    }

    public List<Comment> selectByMovieId(Integer id) {
        return commentMapper.selectByMovieId(id);
    }
    public Comment selectCommentByMovieAndUser(Integer movieId, Integer userId) {
        return commentMapper.selectCommentByMovieAndUser(movieId, userId);
    }
}
