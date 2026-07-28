package com.zhuolikang.exercise.repository;

import com.zhuolikang.exercise.document.ArticleDocument;
import com.zhuolikang.exercise.projection.ArticleSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ArticleSearchRepository extends ElasticsearchRepository<ArticleDocument, Long> {

    // 按标题搜索
    Page<ArticleDocument> findByTitleContaining(String keyword, Pageable pageable);

    // 按内容搜索
    Page<ArticleDocument> findByContentContaining(String keyword, Pageable pageable);

    // 按作者搜索
    Page<ArticleDocument> findByAuthorNameContaining(String authorName, Pageable pageable);

    // 综合搜索（标题+内容）

    @Query("{\"bool\": {\"should\": [{\"match\": {\"title\": \"?0\"}}, {\"match\": {\"content\": \"?0\"}}]}}")
    Page<ArticleSearch> fullTextSearch(String keyword, Pageable pageable);

    // 按专栏搜索
    Page<ArticleDocument> findByColumnId(Long columnId, Pageable pageable);
}