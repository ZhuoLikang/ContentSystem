package com.zhuolikang.exercise.service.impl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.document.ArticleDocument;
import com.zhuolikang.exercise.dto.ArticleCreateDTO;
import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.ArticleDetailDTO;
import com.zhuolikang.exercise.dto.ArticleSavingDTO;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.entity.ArticlePublishApply;
import com.zhuolikang.exercise.mapper.ArticleMapper;
import com.zhuolikang.exercise.mapper.ColumnMapper;
import com.zhuolikang.exercise.projection.ArticleSearch;
import com.zhuolikang.exercise.repository.ArticleSearchRepository;
import com.zhuolikang.exercise.service.ArticlePublishApplyService;
import com.zhuolikang.exercise.service.ArticleService;
import com.zhuolikang.exercise.service.ColumnService;
import com.zhuolikang.exercise.service.SystemMessageService;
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
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    ColumnMapper columnMapper;
    @Autowired
    ArticleSearchRepository articleSearchRepository;
    @Autowired
    SystemMessageService systemMessageService;
    @Autowired
    ColumnService columnService;
    @Autowired
    ArticlePublishApplyService articlePublishApplyService;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchTemplate;  // 需要注入这个
    @Override
    public org.springframework.data.domain.Page<ArticleSearch> searchArticles(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        System.out.println("执行到Pageable pageable = PageRequest.of(page, size);");
        System.out.println(pageable);
        System.out.println(keyword);

        // 1. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .should(QueryBuilders.matchQuery("title", keyword))
                .should(QueryBuilders.matchQuery("content", keyword));

        // 2. 指定返回字段（只返回需要的5个字段）
        FetchSourceFilter sourceFilter = new FetchSourceFilter(
                new String[]{"id", "title", "content", "authorName", "columnName"},
                new String[]{}  // 不排除任何字段
        );

        // 3. 构建 NativeSearchQuery
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .withPageable(pageable)
                .withSourceFilter(sourceFilter)
                .build();

        // 4. 执行查询
        SearchHits<ArticleDocument> searchHits = elasticsearchTemplate.search(
                searchQuery,
                ArticleDocument.class
        );

        // 5. 转换为 ArticleSearch 列表
        List<ArticleSearch> content = searchHits.getSearchHits().stream()
                .map(hit -> {
                    ArticleDocument doc = hit.getContent();
                    return new ArticleSearch(
                            doc.getId(),
                            doc.getTitle(),
                            doc.getContent(),
                            doc.getAuthorName(),
                            doc.getColumnName()
                    );
                })
                .collect(Collectors.toList());

        // 6. 返回 Page 对象
        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public long searchArticlesCount(String keyword) {
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("title", keyword);
        return count(queryWrapper);
    }

    @Override
    @Transactional
    public Article getArticleById(Long id) {
        System.out.println(this.getById(id));
        return this.getById(id);
    }

    @Override
    public boolean saveArticle(ArticleCreateDTO articleCreateDTO){
        Long columnId = getOrCreateColumn(articleCreateDTO);
        Article article = new Article();
        article.setTitle(articleCreateDTO.getTitle());
        article.setContent(articleCreateDTO.getContent());
        article.setAuthorId(articleCreateDTO.getAuthorId());
        article.setAuthorName(articleCreateDTO.getAuthorName());
        article.setColumnId(columnId);
        article.setColumnName(articleCreateDTO.getColumnName());
        ArticleDocument articleDocument = DocumentConverter.toDocument(article);
        articleSearchRepository.save(articleDocument);
        return save(article);
    }

    @Override
    public Long createArticleAndGetId(ArticleSavingDTO articleSavingDTO){
        Article article = new Article();
        article.setTitle(articleSavingDTO.getTitle());
        article.setDescription(articleSavingDTO.getDescription());
        boolean success = this.save(article);
        if (success){
            return article.getId();
        }else{
            return null;
        }
    }

    @Override
    public void renameArticle(Long articleId, String newName){
        articleMapper.updateArticleNameById(articleId, newName);
    }

    @Override
    public void updateWholeArticle(ArticleDetailDTO articleDetailDTO){

    }

    @Override
    public void deleteArticle(Long articleId){
        articleMapper.deleteArticleById(articleId);
    }

    @Override
    public void publishArticle(Long articleId){
        articleMapper.publishArticleById(articleId);

    }

    @Override
    public void checkedArticle(Long articleId){
        articleMapper.checkedArticleById(articleId);
    }


    private Long getOrCreateColumn(ArticleCreateDTO dto){
        String columnName = dto.getColumnName();
        Long authorId = dto.getAuthorId();
        if(columnName == null || columnName.trim().isEmpty()){
            return null;
        }
//        LambdaQueryWrapper<ColumnEntity> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(ColumnEntity::getTitle, columnName).eq(ColumnEntity::getAuthorId, authorId);
//        ColumnEntity columnEntity = columnMapper.selectOne(wrapper);
//        if(columnEntity != null){
//            return columnEntity.getId();
//        }else{
//            ColumnEntity newColumn = new ColumnEntity();
//            newColumn.setTitle(columnName);
//            newColumn.setAuthorId(authorId);
//            newColumn.setAuthorName(dto.getAuthorName());
//            columnMapper.insert(newColumn);
//            return newColumn.getId();
//        }
        System.out.println("columnService.getIdByFullAddress(columnName,authorId);");
        return columnService.getIdByFullAddress(columnName,authorId,dto.getAuthorName());

    }

    @Override
    public IPage<ArticleDTO> getStories(int page){
        Page<ArticleDTO> articleDTOPage = new Page<>(page,10);
        return articleMapper.getStories(articleDTOPage);
    }
    @Override
    @Transactional
    public IPage<ArticleDTO> getMyArticles(Long userId, int page){
        Page<ArticleDTO> articleDTOPage = new Page<>(page,10);
        return articleMapper.getMyArticles(articleDTOPage,userId);
    }
    @Override
    @Transactional
    public void publishArticleByData(ArticleCreateDTO articleCreateDTO){

        Article article = new Article();
        BeanUtils.copyProperties(articleCreateDTO,article);
        article.setColumnName(getAddressesLastName(articleCreateDTO.getColumnName()));
        System.out.println("BeanUtils.copyProperties(articleCreateDTO,article);");
        Long columnId = getOrCreateColumn(articleCreateDTO);
        System.out.println("Long columnId = getOrCreateColumn(articleCreateDTO);");
        System.out.println("准备输出columnId");
        System.out.println(columnId);
        article.setColumnId(columnId);
        this.save(article);
        ArticleDocument doc = DocumentConverter.toDocument(article);
        articleSearchRepository.save(doc);
        Long articleId = article.getId();
        ArticlePublishApply articlePublishApply = new ArticlePublishApply();
        articlePublishApply.setArticleId(articleId);
        articlePublishApply.setTitle(article.getTitle());
        articlePublishApply.setUserId(article.getAuthorId());
        System.out.println("articlePublishApply.setAuthorId(article.getAuthorId());");
        System.out.println(articlePublishApply);
        articlePublishApplyService.save(articlePublishApply);

    }

    public String getAddressesLastName(String addresses) {
        if (addresses == null || addresses.isEmpty()) {
            return addresses;
        }

        int lastDashIndex = addresses.lastIndexOf('-');
        if (lastDashIndex == -1) {
            // 如果没有分隔符，整个字符串就是名字
            return addresses;
        }
        // 返回最后一个分隔符之后的部分
        return addresses.substring(lastDashIndex + 1);
    }

    @Override
    public void publishArticleByEdit(Article article){
        this.updateById(article);
        Long articleId = article.getId();
        ArticlePublishApply articlePublishApply = new ArticlePublishApply();
        articlePublishApply.setArticleId(articleId);
        articlePublishApply.setTitle(article.getTitle());
        articlePublishApply.setUserId(article.getAuthorId());
        articlePublishApplyService.save(articlePublishApply);
    }

    @Override
    public IPage<ArticleDTO> getRootSystemArticles(Long userId, int page){
        Page<ArticleDTO> articleDTOPage = new Page<>(page,10);
        return articleMapper.getRootSystemArticles(articleDTOPage,"系统专栏");
    }
}
