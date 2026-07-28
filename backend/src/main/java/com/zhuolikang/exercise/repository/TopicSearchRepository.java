// TopicSearchRepository.java
package com.zhuolikang.exercise.repository;

import com.zhuolikang.exercise.document.TopicDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface TopicSearchRepository extends ElasticsearchRepository<TopicDocument, Long> {

    // 按内容模糊搜索
    Page<TopicDocument> findByContentContaining(String keyword, Pageable pageable);

    // 按内容分词搜索
    @Query("{\"match\": {\"content\": {\"query\": \"?0\"}}}")
    Page<TopicDocument> searchByContent(String keyword, Pageable pageable);

    // 搜索帖子和回复
    @Query("{\"bool\": {\"should\": [{\"match\": {\"content\": \"?0\"}}]}}")
    Page<TopicDocument> fullTextSearch(String keyword, Pageable pageable);
}