package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Seen;
import com.example.entity.Towatch;
import com.example.exception.CustomException;
import com.example.mapper.TowatchMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


@Service
public class TowatchService {

    @Resource
    private TowatchMapper towatchMapper;
    @Resource
    private MovieWatchStatusChecker movieWatchStatusChecker;

    /**
     * 新增
     */
    public void add(Towatch towatch) {
        // 检查用户是否已观看这部电影
        if (movieWatchStatusChecker.existsSeenRecord(towatch.getUserId(), towatch.getMovieId())) {
            // 如果已观看，则抛出异常
            throw new CustomException(ResultCodeEnum.SEEN_ALREADY_ERROR);
        }
        // 检查电影是否已在待观看列表中
        Towatch dbTowatch = towatchMapper.selectByUserIdAndMovieId(towatch.getUserId(), towatch.getMovieId());
        if (ObjectUtil.isNotEmpty(dbTowatch)) {
            // 如果已在待观看列表中，则抛出异常
            throw new CustomException(ResultCodeEnum.TOWATCH_ALREADY_ERROR);
        } else {
            // 如果不在待观看列表中，则插入电影到待观看列表
            towatchMapper.insert(towatch);
        }
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        towatchMapper.deleteById(id);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            towatchMapper.deleteById(id);
        }
    }

    /**
     * 修改
     */
    public void updateById(Towatch towatch) {
        towatchMapper.updateById(towatch);
    }

    /**
     * 根据ID查询
     */
    public Towatch selectById(Integer id) {
        return towatchMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Towatch> selectAll(Towatch towatch) {
        return towatchMapper.selectAll(towatch);
    }

    /**
     * 分页查询
     */
    public PageInfo<Towatch> selectPage(Towatch towatch, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.USER.name().equals(currentUser.getRole())) {
            towatch.setUserId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Towatch> list = towatchMapper.selectAll(towatch);
        return PageInfo.of(list);
    }
}
