package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.ColumnCreateDTO;
import com.zhuolikang.exercise.dto.ColumnDTO;
import com.zhuolikang.exercise.dto.CommonDTO;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.entity.ColumnEntity;
import org.springframework.stereotype.Service;

import java.util.List;


public interface ColumnService {

    void publishColumn(ColumnCreateDTO columnCreateDTO);

    void publishColumnByEdit(ColumnCreateDTO columnDTO);

    IPage<ColumnDTO> searchColumns(String keyword, int page, int size);

    Long createColumnAndGetId(ColumnDTO columnDTO);

    void deleteColumn(Long id);

    void updateColumnName(Long id, String name);
    Long getIdByFullAddress(String fullAddress,Long authorId,String authorName);

    List<CommonDTO> loadChildrens(Long columnId);

    IPage<ArticleDTO> getChildrenArticles(Long columnId, int page);
    IPage<ColumnEntity> getChildrenColumns(Long columnId, int page);

    IPage<ColumnEntity> getMyColumns(Long userId, int page);

    IPage<ColumnEntity> getRootSystemColumns(Long userId, int page);
}
