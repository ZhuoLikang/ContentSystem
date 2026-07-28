package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.mapper.ArticleMapper;
import com.zhuolikang.exercise.mapper.SystemMessageMapper;
import com.zhuolikang.exercise.service.SystemMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemMessageServiceImpl extends ServiceImpl<SystemMessageMapper, SystemMessage> implements SystemMessageService {
    @Autowired
    SystemMessageMapper systemMessageMapper;
    @Override
    @Transactional
    public IPage<SystemMessage> getSystemMessageList(Long userId, int page) {
        Page<SystemMessage> systemMessagePage = new Page<>(page, 10);
        return systemMessageMapper.getSystemMessageList(systemMessagePage,userId);
    }


}
