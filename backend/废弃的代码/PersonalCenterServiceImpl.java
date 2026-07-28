package com.zhuolikang.exercise.service.impl;

import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.ColumnDTO;
import com.zhuolikang.exercise.dto.CommonDTO;
import com.zhuolikang.exercise.dto.UserDetailInfoDTO;
import com.zhuolikang.exercise.entity.FavouriteArticle;
import com.zhuolikang.exercise.entity.FavouriteColumn;
import com.zhuolikang.exercise.entity.User;
import com.zhuolikang.exercise.mapper.*;
import com.zhuolikang.exercise.service.PersonalCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;



@Service
public class PersonalCenterServiceImpl implements PersonalCenterService {

    @Autowired
    private FavouriteArticleMapper favouriteArticleMapper;

    @Autowired
    FavouriteColumnMapper favouriteColumnMapper;

    @Autowired
    ColumnMapper columnMapper;

    @Autowired
    ArticleMapper articleMapper;

    @Autowired
    UserMapper userMapper;


    @Override
    public User getUserDetailInfoByUserId(Long userId){
        return userMapper.getUserById(userId);
    }

    @Override
    public List<CommonDTO> getMyFavouriteItems(Long userId){
        List<FavouriteArticle> favouriteArticles = favouriteArticleMapper.getArticlesByUserId(userId);
        List<FavouriteColumn> favouriteColumns = favouriteColumnMapper.getFavouriteColumns(userId);
        ArticleDTO articleDTO = new ArticleDTO();
        ColumnDTO columnDTO = new ColumnDTO();
        CommonDTO commonDTO = new CommonDTO();
        List<CommonDTO> commonDTOS = new ArrayList<CommonDTO>();
        for(FavouriteArticle favouriteArticle : favouriteArticles){
            articleDTO = articleMapper.getArticleById(favouriteArticle.getArticleId());
            commonDTO.setId(articleDTO.getId());
            commonDTO.setTitle(articleDTO.getTitle());
            commonDTO.setType("article");
            commonDTO.setAuthorId(articleDTO.getAuthorId());
            commonDTO.setAuthorName(articleDTO.getAuthorName());
            commonDTO.setDescription(articleDTO.getDescription());
            commonDTO.setCreateTime(articleDTO.getCreateTime());
            commonDTOS.add(commonDTO);
        }
        for(FavouriteColumn favouriteColumn : favouriteColumns){
            columnDTO = columnMapper.getColumnById(favouriteColumn.getColumnId());
            commonDTO.setId(columnDTO.getId());
            commonDTO.setTitle(columnDTO.getTitle());
            commonDTO.setType("column");
            commonDTO.setAuthorId(columnDTO.getAuthorId());
            commonDTO.setAuthorName(columnDTO.getAuthorName());
            commonDTO.setDescription(columnDTO.getDescription());
            commonDTO.setCreateTime(columnDTO.getCreateTime());
            commonDTOS.add(commonDTO);
        }
        return commonDTOS;
    }

    @Override
    public List<CommonDTO> getMyItems(Long userId){
        List<ArticleDTO> articleDTOS = articleMapper.getArticlesByUserId(userId);
        List<ColumnDTO> columnDTOS = columnMapper.getColumnsByUserId(userId);
        CommonDTO commonDTO = new CommonDTO();
        List<CommonDTO> commonDTOS = new ArrayList<CommonDTO>();
        for(ArticleDTO articleDTO:articleDTOS){
            commonDTO.setId(articleDTO.getId());
            commonDTO.setTitle(articleDTO.getTitle());
            commonDTO.setType("article");
            commonDTO.setAuthorId(articleDTO.getAuthorId());
            commonDTO.setAuthorName(articleDTO.getAuthorName());
            commonDTO.setDescription(articleDTO.getDescription());
            commonDTO.setCreateTime(articleDTO.getCreateTime());
            commonDTOS.add(commonDTO);
        }
        for(ColumnDTO columnDTO:columnDTOS){
            commonDTO.setId(columnDTO.getId());
            commonDTO.setTitle(columnDTO.getTitle());
            commonDTO.setType("column");
            commonDTO.setAuthorId(columnDTO.getAuthorId());
            commonDTO.setAuthorName(columnDTO.getAuthorName());
            commonDTO.setDescription(columnDTO.getDescription());
            commonDTO.setCreateTime(columnDTO.getCreateTime());
            commonDTOS.add(commonDTO);
        }
        return commonDTOS;
    }




}
