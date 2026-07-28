package com.zhuolikang.exercise.service;

import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.ColumnDTO;
import com.zhuolikang.exercise.dto.CommonDTO;
import com.zhuolikang.exercise.dto.UserDetailInfoDTO;
import com.zhuolikang.exercise.entity.User;

import java.util.List;

public interface PersonalCenterService {



    User getUserDetailInfoByUserId(Long userId);

    List<CommonDTO> getMyFavouriteItems(Long userId);

    List<CommonDTO> getMyItems(Long userId);
}
