// ViewSearchRepository.java
package com.zhuolikang.exercise.repository;

import com.zhuolikang.exercise.document.ViewDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ViewSearchRepository extends ElasticsearchRepository<ViewDocument, Long> {

    // 按观点搜索
    Page<ViewDocument> findByAttitudeContaining(String keyword, Pageable pageable);

    // 按理由搜索
    Page<ViewDocument> findByReasonContaining(String keyword, Pageable pageable);

    // 搜索某个话题下的观点
    Page<ViewDocument> findByTopicId(Long topicId, Pageable pageable);

    // 综合搜索观点
    @Query("{\"bool\": {\"should\": [{\"match\": {\"attitude\": \"?0\"}}, {\"match\": {\"reason\": \"?0\"}}]}}")
    Page<ViewDocument> fullTextSearch(String keyword, Pageable pageable);
}