package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.ColumnPublishApply;
import com.zhuolikang.exercise.mapper.ColumnPublishApplyMapper;
import com.zhuolikang.exercise.service.ColumnPublishApplyService;
import org.springframework.stereotype.Service;

@Service
public class ColumnPublishApplyServiceImpl
        extends ServiceImpl<ColumnPublishApplyMapper, ColumnPublishApply>
        implements ColumnPublishApplyService {
}
