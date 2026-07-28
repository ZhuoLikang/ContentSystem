package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.View;
import com.zhuolikang.exercise.dto.ViewDTO;
import com.zhuolikang.exercise.projection.ViewSearch;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ViewService extends IService<View> {
    List<View> getViewsByTopicId(Long topicId);
    List<View> getCommentsByViewId(Long viewId);
    View getViewDetail(Long viewId);
    boolean createView(View view);
    boolean likeView(Long viewId);
    Page<ViewSearch> searchViews(String keyword, int page);

    boolean publishView(Long viewId);

    IPage<ViewDTO> getMyViews(Long userId, int page);

    IPage<ViewDTO> getViewComments(Long viewId,int pageNumber);

    void publishViewByData(View view);

    void publishViewByEdit(View view);
}
