package org.example.aispringboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.KnowledgeArticle;
import org.example.aispringboot.entity.KnowledgeCategory;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.mapper.KnowledgeArticleMapper;
import org.example.aispringboot.mapper.KnowledgeCategoryMapper;
import org.example.aispringboot.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 知识文章服务
 */
@Service
public class KnowledgeService {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private KnowledgeCategoryMapper categoryMapper;

    @Resource
    private KnowledgeArticleMapper articleMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 分类列表（前端需要 categoryId / categoryName）
     */
    public List<Map<String, Object>> categoryTree() {
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(KnowledgeCategory::getSortOrder).orderByAsc(KnowledgeCategory::getId);
        List<KnowledgeCategory> categories = categoryMapper.selectList(wrapper);
        List<Map<String, Object>> list = new ArrayList<>();
        for (KnowledgeCategory c : categories) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("categoryId", c.getId());
            row.put("categoryName", c.getName());
            row.put("parentId", c.getParentId());
            row.put("description", c.getDescription());
            row.put("sortOrder", c.getSortOrder());
            list.add(row);
        }
        return list;
    }

    /**
     * 文章分页
     */
    public Map<String, Object> articlePage(int currentPage, int pageSize, String title, String status, Long categoryId, String sort) {
        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(title)) {
            wrapper.like(KnowledgeArticle::getTitle, title.trim());
        }
        if (StrUtil.isNotBlank(status)) {
            try {
                wrapper.eq(KnowledgeArticle::getStatus, Integer.valueOf(status.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        if (categoryId != null) {
            wrapper.eq(KnowledgeArticle::getCategoryId, categoryId);
        }
        if ("readCount".equalsIgnoreCase(sort)) {
            // 推荐阅读：按阅读量倒序
            wrapper.orderByDesc(KnowledgeArticle::getReadCount).orderByDesc(KnowledgeArticle::getUpdatedAt);
        } else {
            wrapper.orderByDesc(KnowledgeArticle::getUpdatedAt).orderByDesc(KnowledgeArticle::getCreatedAt);
        }

        Long total = articleMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (currentPage - 1) * pageSize + ", " + pageSize);
        List<KnowledgeArticle> articles = articleMapper.selectList(wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (KnowledgeArticle article : articles) {
            records.add(toRecord(article, false));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("currentPage", currentPage);
        result.put("pageSize", pageSize);
        return result;
    }

    /**
     * 文章详情
     * @param countView true 时阅读量 +1（前台查看详情使用，后台编辑不回加）
     */
    public Map<String, Object> articleDetail(String id, boolean countView) {
        KnowledgeArticle article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "文章不存在", null);
        }
        if (countView) {
            int readCount = article.getReadCount() == null ? 0 : article.getReadCount();
            article.setReadCount(readCount + 1);
            articleMapper.updateById(article);
        }
        return toRecord(article, true);
    }

    /**
     * 新增文章
     */
    public String createArticle(KnowledgeArticle body, Long userId) {
        if (StrUtil.isBlank(body.getTitle())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文章标题不能为空", null);
        }
        if (body.getCategoryId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文章分类不能为空", null);
        }
        if (StrUtil.isBlank(body.getContent())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文章内容不能为空", null);
        }
        String id = StrUtil.isBlank(body.getId()) ? UUID.randomUUID().toString() : body.getId();
        LocalDateTime now = LocalDateTime.now();
        KnowledgeArticle article = KnowledgeArticle.builder()
                .id(id)
                .categoryId(body.getCategoryId())
                .title(body.getTitle().trim())
                .summary(body.getSummary())
                .content(body.getContent())
                .coverImage(body.getCoverImage())
                .tags(body.getTags())
                .authorId(userId)
                .readCount(0)
                .status(0)
                .createdAt(now)
                .updatedAt(now)
                .build();
        articleMapper.insert(article);
        return id;
    }

    /**
     * 更新文章
     */
    public void updateArticle(String id, KnowledgeArticle body) {
        KnowledgeArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "文章不存在", null);
        }
        if (StrUtil.isBlank(body.getTitle())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文章标题不能为空", null);
        }
        if (body.getCategoryId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文章分类不能为空", null);
        }
        existing.setTitle(body.getTitle().trim());
        existing.setCategoryId(body.getCategoryId());
        existing.setSummary(body.getSummary());
        existing.setContent(body.getContent());
        existing.setCoverImage(body.getCoverImage());
        existing.setTags(body.getTags());
        existing.setUpdatedAt(LocalDateTime.now());
        articleMapper.updateById(existing);
    }

    /**
     * 修改文章状态：0-草稿 1-已发布 2-已下线
     */
    public void changeStatus(String id, String status) {
        KnowledgeArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "文章不存在", null);
        }
        if (StrUtil.isBlank(status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "状态不能为空", null);
        }
        int statusCode;
        try {
            statusCode = Integer.parseInt(status.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "状态格式不正确", null);
        }
        existing.setStatus(statusCode);
        if (statusCode == 1 && existing.getPublishedAt() == null) {
            existing.setPublishedAt(LocalDateTime.now());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        articleMapper.updateById(existing);
    }

    /**
     * 删除文章
     */
    public void deleteArticle(String id) {
        articleMapper.deleteById(id);
    }

    private Map<String, Object> toRecord(KnowledgeArticle article, boolean withDetail) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", article.getId());
        row.put("title", article.getTitle());
        row.put("categoryId", article.getCategoryId());
        row.put("summary", article.getSummary());
        row.put("coverImage", article.getCoverImage());
        row.put("tags", article.getTags());
        row.put("authorName", getAuthorName(article.getAuthorId()));
        row.put("readCount", article.getReadCount() == null ? 0 : article.getReadCount());
        // 前端按字符串比较状态，统一转成字符串
        row.put("status", article.getStatus() == null ? "0" : String.valueOf(article.getStatus()));
        row.put("updatedAt", article.getUpdatedAt() == null ? null : article.getUpdatedAt().format(DTF));
        row.put("createdAt", article.getCreatedAt() == null ? null : article.getCreatedAt().format(DTF));
        if (withDetail) {
            row.put("content", article.getContent());
            List<String> tagArray = StrUtil.isBlank(article.getTags())
                    ? new ArrayList<>()
                    : Arrays.stream(article.getTags().split(",")).map(String::trim).filter(StrUtil::isNotBlank).toList();
            row.put("tagArray", tagArray);
        }
        return row;
    }

    private String getAuthorName(Long authorId) {
        if (authorId == null) {
            return "系统管理员";
        }
        User user = userMapper.selectById(authorId);
        if (user == null) {
            return "系统管理员";
        }
        return StrUtil.isNotBlank(user.getNickname()) ? user.getNickname() : user.getUsername();
    }
}
