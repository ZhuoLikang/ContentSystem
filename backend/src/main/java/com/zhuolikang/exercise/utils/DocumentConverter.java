package com.zhuolikang.exercise.utils;

import com.zhuolikang.exercise.document.*;
import com.zhuolikang.exercise.entity.*;
import org.springframework.beans.BeanUtils;

public class DocumentConverter {

    public static TopicDocument toDocument(Topic topic) {
        if (topic == null) return null;
        TopicDocument doc = new TopicDocument();
        BeanUtils.copyProperties(topic, doc);
        return doc;
    }

    public static ArticleDocument toDocument(Article article) {
        if (article == null) return null;
        ArticleDocument doc = new ArticleDocument();
        BeanUtils.copyProperties(article, doc);
        return doc;
    }

    public static ColumnDocument toDocument(ColumnEntity column) {
        if (column == null) return null;
        ColumnDocument doc = new ColumnDocument();
        BeanUtils.copyProperties(column, doc);
        return doc;
    }

    public static ViewDocument toDocument(View view) {
        if (view == null) return null;
        ViewDocument doc = new ViewDocument();
        BeanUtils.copyProperties(view, doc);
        return doc;
    }

    public static UserDocument toDocument(User user) {
        if (user == null) return null;
        UserDocument doc = new UserDocument();
        BeanUtils.copyProperties(user, doc);
        // 注意：密码不复制
        return doc;
    }
}