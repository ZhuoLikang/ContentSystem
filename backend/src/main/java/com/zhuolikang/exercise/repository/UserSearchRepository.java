// UserSearchRepository.java
package com.zhuolikang.exercise.repository;

import com.zhuolikang.exercise.document.UserDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface UserSearchRepository extends ElasticsearchRepository<UserDocument, Long> {

    // 按用户名搜索
    Page<UserDocument> findByUsernameContaining(String keyword, Pageable pageable);

    // 精确按邮箱搜索
    UserDocument findByEmail(String email);

    // 综合搜索
    @Query("{\"bool\": {\"should\": [{\"match\": {\"username\": \"?0\"}}, {\"match\": {\"email\": \"?0\"}}]}}")
    Page<UserDocument> searchUser(String keyword, Pageable pageable);
}