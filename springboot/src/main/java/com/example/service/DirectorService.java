package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.common.enums.StatusEnum;
import com.example.entity.Account;
import com.example.entity.Director;
import com.example.exception.CustomException;
import com.example.mapper.DirectorMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 导演业务处理
 **/
@Service
public class DirectorService {

    @Resource
    private DirectorMapper directorMapper;

    /**
     * 新增
     */
    public void add(Director director) {
        Director dbDirector = directorMapper.selectByUsername(director.getUsername());
        if (ObjectUtil.isNotNull(dbDirector)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        if (ObjectUtil.isEmpty(director.getPassword())) {
            director.setPassword(Constants.USER_DEFAULT_PASSWORD);
        }
        if (ObjectUtil.isEmpty(director.getName())) {
            director.setName(director.getUsername());
        }
        if (ObjectUtil.isEmpty(director.getStatus())){
            director.setStatus(StatusEnum.CHECK_OK.status);
        }
        director.setRole(RoleEnum.DIRECTOR.name());
        directorMapper.insert(director);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        directorMapper.deleteById(id);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            directorMapper.deleteById(id);
        }
    }

    /**
     * 修改
     */
    public void updateById(Director director) {
        directorMapper.updateById(director);
    }

    /**
     * 根据ID查询
     */
    public Director selectById(Integer id) {
        return directorMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Director> selectAll(Director director) {
        return directorMapper.selectAll(director);
    }

    /**
     * 分页查询
     */
    public PageInfo<Director> selectPage(Director director, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Director> list = directorMapper.selectAll(director);
        return PageInfo.of(list);
    }

    /**
     * 登录
     */
    public Account login(Account account) {
        Account dbDirector = directorMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbDirector)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!account.getPassword().equals(dbDirector.getPassword())) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String tokenData = dbDirector.getId() + "-" + RoleEnum.DIRECTOR.name();
        String token = TokenUtils.createToken(tokenData, dbDirector.getPassword());
        dbDirector.setToken(token);
        return dbDirector;
    }

    /**
     * 注册
     */
    public void register(Account account) {
        Director director = new Director();
        BeanUtils.copyProperties(account, director);
        add(director);
    }

    /**
     * 修改密码
     */
    public void updatePassword(Account account) {
        Director dbDirector = directorMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbDirector)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!account.getPassword().equals(dbDirector.getPassword())) {
            throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
        }
        dbDirector.setPassword(account.getNewPassword());
        directorMapper.updateById(dbDirector);
    }

}
