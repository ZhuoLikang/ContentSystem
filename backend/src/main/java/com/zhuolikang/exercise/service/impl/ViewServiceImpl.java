package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.document.ViewDocument;
import com.zhuolikang.exercise.entity.View;
import com.zhuolikang.exercise.dto.ViewDTO;
import com.zhuolikang.exercise.entity.ViewPublishApply;
import com.zhuolikang.exercise.mapper.ViewMapper;
import com.zhuolikang.exercise.projection.ViewSearch;
import com.zhuolikang.exercise.repository.ViewSearchRepository;
import com.zhuolikang.exercise.service.SystemMessageService;
import com.zhuolikang.exercise.service.ViewPublishApplyService;
import com.zhuolikang.exercise.service.ViewService;
import com.zhuolikang.exercise.utils.DocumentConverter;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ViewServiceImpl extends ServiceImpl<ViewMapper, View> implements ViewService {
    @Autowired
    SystemMessageService systemMessageService;
    @Autowired
    ViewMapper viewMapper;
    @Autowired
    ViewPublishApplyService viewPublishApplyService;
    @Autowired
    ViewSearchRepository viewSearchRepository;
    @Autowired
    ElasticsearchRestTemplate elasticsearchTemplate;
    @Override
    public List<View> getViewsByTopicId(Long topicId) {
        LambdaQueryWrapper<View> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(View::getTopicId, topicId);
        wrapper.isNull(View::getParentViewId);
        wrapper.orderByDesc(View::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public List<View> getCommentsByViewId(Long viewId) {
        LambdaQueryWrapper<View> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(View::getParentViewId, viewId);
        wrapper.orderByDesc(View::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public View getViewDetail(Long viewId) {
        View view = this.getById(viewId);


        return view;
    }

    @Override
    public boolean createView(View view) {
        view.setLikeCount(0);
        view.setCommentCount(0);
        return this.save(view);
    }

    @Override
    public boolean likeView(Long viewId) {
        View view = this.getById(viewId);
        if (view != null) {
            view.setLikeCount(view.getLikeCount() + 1);
            return this.updateById(view);
        }
        return false;
    }

    @Override
    public org.springframework.data.domain.Page<ViewSearch> searchViews(String keyword, int pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber, 10);
        System.out.println("执行到Pageable pageable = PageRequest.of(page, size);");
        System.out.println(pageable);
        System.out.println(keyword);

        // 1. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .should(QueryBuilders.matchQuery("attitude", keyword))
                .should(QueryBuilders.matchQuery("reason", keyword));

        // 2. 指定返回字段（只返回需要的5个字段）
        FetchSourceFilter sourceFilter = new FetchSourceFilter(
                new String[]{"id", "attitude"},
                new String[]{}  // 不排除任何字段
        );

        // 3. 构建 NativeSearchQuery
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .withPageable(pageable)
                .withSourceFilter(sourceFilter)
                .build();

        // 4. 执行查询
        SearchHits<ViewDocument> searchHits = elasticsearchTemplate.search(
                searchQuery,
                ViewDocument.class
        );

        // 5. 转换为 ArticleSearch 列表
        List<ViewSearch> content = searchHits.getSearchHits().stream()
                .map(hit -> {
                    ViewDocument doc = hit.getContent();
                    return new ViewSearch(
                            doc.getAttitude(),
                            doc.getId()

                                        );
                })
                .collect(Collectors.toList());

        // 6. 返回 Page 对象
        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public boolean publishView(Long viewId){

        View view = this.getById(viewId);
        view.setStatus(2);
        return this.updateById(view);
    }

    @Override
    public IPage<ViewDTO> getMyViews(Long userId, int pageNumber){
        Page<ViewDTO> page = new Page<>(pageNumber, 10);
        return viewMapper.getMyViews(page,userId);
    }
    @Override
    public IPage<ViewDTO> getViewComments(Long viewId,int pageNumber){
        Page<ViewDTO> page = new Page<>(pageNumber, 10);
        return viewMapper.getViewComments(page,viewId);
    }
    @Override
    @Transactional
    public void publishViewByData(View view){
        this.save(view);
        ViewDocument viewDocument = DocumentConverter.toDocument(view);
        viewSearchRepository.save(viewDocument);
        Long viewId = view.getId();
        ViewPublishApply viewPublishApply = new ViewPublishApply();
        viewPublishApply.setViewId(viewId);
        viewPublishApply.setAttitude(view.getAttitude());
        viewPublishApply.setAuthorId(view.getUserId());
        viewPublishApplyService.save(viewPublishApply);
    }
    @Override
    public void publishViewByEdit(View view){
        this.updateById(view);
        Long viewId = view.getId();
        ViewPublishApply viewPublishApply = new ViewPublishApply();
        viewPublishApply.setViewId(viewId);
        viewPublishApply.setAttitude(view.getAttitude());
        viewPublishApply.setAuthorId(viewPublishApply.getAuthorId());
        viewPublishApplyService.save(viewPublishApply);
    }
}
