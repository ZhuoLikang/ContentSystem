package com.zhuolikang.exercise.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.ColumnCreateDTO;
import com.zhuolikang.exercise.dto.ColumnDTO;
import com.zhuolikang.exercise.dto.CommonDTO;
import com.zhuolikang.exercise.entity.*;
import com.zhuolikang.exercise.mapper.ArticleMapper;
import com.zhuolikang.exercise.mapper.ColumnMapper;
import com.zhuolikang.exercise.service.ColumnPublishApplyService;
import com.zhuolikang.exercise.service.ColumnService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ColumnServiceImpl extends ServiceImpl<ColumnMapper,ColumnEntity> implements ColumnService {

    @Autowired
    ColumnMapper columnMapper;

    @Autowired
    ArticleMapper articleMapper;
    @Autowired
    ColumnPublishApplyService columnPublishApplyService;

    @Override
    @Transactional
    public void publishColumn(ColumnCreateDTO columnCreateDTO) {
        System.out.println("执行到publishColumn");
        ColumnEntity columnEntity = new ColumnEntity();
        BeanUtils.copyProperties(columnCreateDTO, columnEntity);
        columnEntity.setTitle(getAddressesLastName(transformString(columnCreateDTO.getColumnName())));
        Long parentId = getIdByFullAddress(columnCreateDTO.getColumnName(),columnCreateDTO.getAuthorId(),columnCreateDTO.getAuthorName());
        columnEntity.setParentId(parentId);
        ColumnPublishApply columnPublishApply = new ColumnPublishApply();
        columnMapper.insert(columnEntity);
        columnPublishApply.setColumnId(columnEntity.getId());
        columnPublishApply.setColumnName(columnEntity.getTitle());
        columnPublishApply.setAuthorId(columnEntity.getAuthorId());
        columnPublishApplyService.save(columnPublishApply);
        System.out.println("执行到columnMapper.insert(columnEntity);");
        System.out.println(columnCreateDTO.getTitle());

    }

    //这一个用处不确定，更新？重命名？
    @Override
    public void publishColumnByEdit(ColumnCreateDTO columnCreateDTO) {
        System.out.println(columnCreateDTO);
        ColumnEntity columnEntity = new ColumnEntity();
        BeanUtils.copyProperties(columnCreateDTO, columnEntity);
        Long parentId = getIdByFullAddress(columnCreateDTO.getColumnName(),columnCreateDTO.getAuthorId(),columnCreateDTO.getAuthorName());
        columnEntity.setParentId(parentId);
        ColumnPublishApply columnPublishApply = new ColumnPublishApply();
        columnPublishApply.setColumnId(columnEntity.getId());
        columnPublishApply.setColumnName(columnEntity.getTitle());
        columnPublishApply.setAuthorId(columnEntity.getAuthorId());
        columnPublishApplyService.save(columnPublishApply);
        columnMapper.updateById(columnEntity);

    }

    @Override
    public IPage<ColumnDTO> searchColumns(String keyword, int page, int size) {
        Page<ColumnDTO> columnDTOPage = new Page<>(page,size);
        return columnMapper.searchColumns(columnDTOPage,keyword);
    }
    @Override
    public Long createColumnAndGetId(ColumnDTO columnDTO){
        ColumnEntity columnEntity = new ColumnEntity();
        columnEntity.setDescription(columnDTO.getDescription());
        columnEntity.setTitle(columnDTO.getTitle());
        boolean success = this.save(columnEntity);
        if(success){
            return columnEntity.getId();
        }else{
            return null;
        }
    }

    @Override
    @Transactional
    public void deleteColumn(Long columnId){

        ColumnEntity columnEntity = columnMapper.selectById(columnId);
        List<ColumnIdNameMapping> columnIdNameMappings = columnMapper.getAllColumnIdNameMappings(columnEntity.getAuthorId());
        List<ArticleIdNameMapping> articleIdNameMappings = articleMapper.getAllArticleIdNameMapping(columnEntity.getAuthorId());
        List<Long> toDeletedColumnIds = new ArrayList<Long>();
        List<Long> toDeletedArticleIds = new ArrayList<Long>();
        Queue<ColumnIdNameMapping> queue = new LinkedList<ColumnIdNameMapping>();
        ColumnIdNameMapping parent = new ColumnIdNameMapping();
        for (ColumnIdNameMapping columnIdNameMapping:columnIdNameMappings){
            if(columnIdNameMapping.getId().equals(columnId)){
                parent=columnIdNameMapping;
            }
        }
        queue.add(parent);
        while(!queue.isEmpty()){
            for(ColumnIdNameMapping columnIdNameMapping:columnIdNameMappings){
                if(columnIdNameMapping.getParentId().equals(queue.peek().getId())){
                    queue.add(columnIdNameMapping);
                    toDeletedColumnIds.add(columnIdNameMapping.getId());
                }
            }
            for(ArticleIdNameMapping articleIdNameMapping: articleIdNameMappings){
                if(articleIdNameMapping.getParentId()==queue.peek().getId()){
                    toDeletedArticleIds.add(articleIdNameMapping.getId());
                }
            }
            queue.poll();
        }
        for(Long id: toDeletedColumnIds){
            columnMapper.deleteColumn(id);
        }
        for(Long id: toDeletedArticleIds){
            articleMapper.deleteArticleById(id);
        }
    }

    @Override
    public void updateColumnName(Long id, String name){
        columnMapper.updateColumnName(id,name);
    }

    @Override
    @Transactional
    public Long getIdByFullAddress(String fullAddress,Long authorId,String authorName){
        String[] addresses = fullAddress.split("-");

        //这里如果性能优化的话绝对不应该把这些所有数据全部读进去内存的，应该改成让数据库去找目标满足项才是可以的，比如直接让mapper自己查,哦好像没有问题了因为就是是columnMapper.getAllColumnIdNameMappings(authorId);
        List<ColumnIdNameMapping> columnIdNameMappings = columnMapper.getAllColumnIdNameMappings(authorId);
        System.out.println(columnIdNameMappings);
        //匹配个数，比如a-b-c-d作为专栏名，然后我们找到了匹配成功两个a-b，matchCount的话就是2这样子就比较好理解
        int matchCount = 0;

        Long lastParentId = null;
        //前面两个for循环的目的是要搞什么东西呢，对的应该是记录到第一个不匹配的addresses数组索引，而不是匹配的最后一个索引是吧，这就清楚了
        //考虑边界就是一开始是为0的，如果第一个不匹配呢
        for(int i=0;i<columnIdNameMappings.size();i++){
            if(columnIdNameMappings.get(i).getTitle()==addresses[matchCount]){
                if(columnIdNameMappings.get(i).getParentId()==null&&addresses.length==1){
                    return columnIdNameMappings.get(i).getId();
                }
                //此时找到了一个项的title和addreess[i]相等，但是还是不能直接获取他的id得看他的父亲的title和address[i-1]是否相等
                for(int j=0;j<columnIdNameMappings.size();j++){
                    if(Objects.equals(columnIdNameMappings.get(j).getId(), columnIdNameMappings.get(i).getParentId())){
                        if(columnIdNameMappings.get(j).getTitle()==addresses[i - 1]){
                            lastParentId = columnIdNameMappings.get(i).getId();
                            if(matchCount==(addresses.length)){
                                return columnIdNameMappings.get(i).getId();
                            }
                            matchCount++;
                        }
                    }
                }
            }
        }
        System.out.println("System.out.println(matchCount);");
        System.out.println(matchCount);
        //如果currentIndex小于addresses.length-1说明后面的地址需要自己新建专栏
        //不是还得就是搞定这一个上层的id才行才可以创建后面的column对象
        for(int i=matchCount;i<addresses.length;i++){
            ColumnEntity columnEntity = new ColumnEntity();
            columnEntity.setParentId(lastParentId);
            columnEntity.setTitle(addresses[i]);
            columnEntity.setAuthorId(authorId);
            columnEntity.setAuthorName(authorName);
            boolean success = this.save(columnEntity);
            ColumnPublishApply columnPublishApply = new ColumnPublishApply();
            columnPublishApply.setColumnId(columnEntity.getId());
            columnPublishApply.setColumnName(columnEntity.getTitle());
            columnPublishApply.setAuthorId(columnEntity.getAuthorId());
            columnPublishApplyService.save(columnPublishApply);
            lastParentId = columnEntity.getId();


        }
        return lastParentId;

    }
    public String transformString(String rawString) {
        if (rawString == null || rawString.isEmpty()) {
            return rawString;
        }

        int lastDashIndex = rawString.lastIndexOf('-');
        if (lastDashIndex == -1) {
            // 如果没有分隔符，返回空字符串
            return "";
        }
        // 返回最后一个分隔符之前的部分
        return rawString.substring(0, lastDashIndex);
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
    public List<CommonDTO> loadChildrens(Long columnId){
        List<ArticleDTO> articleDTOS = articleMapper.getArticlesByColumnId(columnId);
        List<ColumnDTO> columnDTOS = columnMapper.getColumnsByParentId(columnId);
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

    @Override
    public IPage<ArticleDTO> getChildrenArticles(Long columnId, int page){
        Page<ArticleDTO> articleDTOPage = new Page<>(page,10);
        return articleMapper.getChildrenArticles(articleDTOPage,columnId);
    }

    @Override
    public IPage<ColumnEntity> getChildrenColumns(Long columnId, int page){
        QueryWrapper<ColumnEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id",columnId);
        Page<ColumnEntity> columnEntityPage = new Page<>(page,10);
        return this.page(columnEntityPage,queryWrapper);

    }
    @Override
    public IPage<ColumnEntity> getMyColumns(Long userId, int page){
        QueryWrapper<ColumnEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("author_id",userId);
        Page<ColumnEntity> columnEntityPage = new Page<>(page,10);
        return this.page(columnEntityPage,queryWrapper);
    }

    @Override
    public IPage<ColumnEntity> getRootSystemColumns(Long userId, int page){
        IPage<ColumnEntity> columnEntityPage = new Page<>(page,10);
        return columnMapper.getRootSystemColumns(columnEntityPage,"系统专栏");
    }
}
