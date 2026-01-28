package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Movie;
import com.example.entity.Seen;
import com.example.entity.Towatch;
import com.example.mapper.TowatchMapper;
import com.example.mapper.MovieMapper;
import com.example.exception.CustomException;
import com.example.mapper.SeenMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


@Service
public class SeenService {

    @Resource
    private SeenMapper seenMapper;
    @Resource
    private TowatchMapper towatchMapper;
    @Resource
    private MovieMapper movieMapper;
    @Resource
    private MovieWatchStatusChecker movieWatchStatusChecker;

  public void add(Seen seen) {
      // 检查是否存在待观看记录
      if (movieWatchStatusChecker.existsTowatchRecord(seen.getUserId(), seen.getMovieId())) {
          // 如果存在待观看记录，则删除
          towatchMapper.deleteByUserIdAndMovieId(seen.getUserId(), seen.getMovieId());
      }
      // 检查是否存在已观看记录
      Seen dbSeen = seenMapper.selectByUserIdAndMovieId(seen.getUserId(), seen.getMovieId());
      if (ObjectUtil.isNotEmpty(dbSeen)) {
          // 如果已存在已观看记录，则抛出异常
          throw new CustomException(ResultCodeEnum.SEEN_ALREADY_ERROR);
      } else {
          // 如果不存在已观看记录，则插入
          seenMapper.insert(seen);
          Movie movie = movieMapper.selectById(seen.getMovieId());
          movie.setCount(movie.getCount() + 1);
          movieMapper. updateById(movie);
      }

  }


 
    /**
     * 删除
     */
    public void deleteById(Integer id) {
        seenMapper.deleteById(id);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            seenMapper.deleteById(id);
        }
    }

    /**
     * 修改
     */
    public void updateById(Seen seen) {
        seenMapper.updateById(seen);
    }

    /**
     * 根据ID查询
     */
    public Seen selectById(Integer id) {
        return seenMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Seen> selectAll(Seen seen) {
        return seenMapper.selectAll(seen);
    }

    /**
     * 分页查询
     */
    public PageInfo<Seen> selectPage(Seen seen, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.USER.name().equals(currentUser.getRole())) {
            seen.setUserId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Seen> list = seenMapper.selectAll(seen);
        return PageInfo.of(list);
    }
}
