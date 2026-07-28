// ColumnSearchRepository.java
package com.zhuolikang.exercise.repository;

import com.zhuolikang.exercise.document.ColumnDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ColumnSearchRepository extends ElasticsearchRepository<ColumnDocument, Long> {

    // 按专栏名搜索
    Page<ColumnDocument> findByTitleContaining(String keyword, Pageable pageable);

    // 按描述搜索
    Page<ColumnDocument> findByDescriptionContaining(String keyword, Pageable pageable);

    // 综合搜索
    @Query("{\"bool\": {\"should\": [{\"match\": {\"title\": \"?0\"}}, {\"match\": {\"description\": \"?0\"}}, {\"match\": {\"authorName\": \"?0\"}}]}}")
    Page<ColumnDocument> fullTextSearch(String keyword, Pageable pageable);

    // 找热门专栏
    Page<ColumnDocument> findByOrderByFollowerCountDesc(Pageable pageable);
}