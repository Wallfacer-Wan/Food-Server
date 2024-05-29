package com.weiyun.food.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.config.RedisClient;
import com.weiyun.food.mapper.MeasureMapper;
import com.weiyun.food.mapper.PostMapper;
import com.weiyun.food.pojo.*;
import com.weiyun.food.service.PostService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisZSetCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {
    @Autowired
    private RedisClient redisClient;

    @Autowired
    private StringRedisTemplate redisTemplate;
    private String PREFIX = "article:";
    private String ID = "id:";
    private String USERID = "userId:";
    @Resource
    private PostMapper postMapper;
    @Resource
    private MeasureMapper measureMapper;

    @Override
    @Transactional
    public RespBean postArticle(PostVo postVo) {
        Post post = postVo.getPost();
        post.setCreateTime(new Date());
        post.setId(0);
        post.setLikes(0);
        int insert = postMapper.insert(post);
        List<Measure> measures = postVo.getMeasures();
        measures.forEach(measure -> {
            measure.setId(0);
            measure.setPostId(post.getId());
        });
        measureMapper.insertForeach(measures);
        return RespBean.success("发布成功");
    }

    @Override
    public PostVo getArticleById(int id) {
//        String data = redisClient.getString(PREFIX + id);
//        PostVo postVo;
//        if (!StringUtils.isBlank(data)) {
//            System.out.println("redis");
//            postVo = JSONObject.parseObject(data, PostVo.class);
//        } else {
//            System.out.println("mysql");
//
//            redisClient.setString(PREFIX + id, JSONObject.toJSONString(postVo), 60 * 60l);
//        }
        PostVo postVo;
        Post post = postMapper.selectById(id);
        List<Measure> measures = measureMapper.selectByPostId(post.getId());
        postVo = new PostVo(post, measures);
        postVo.setIngredients(getIngredientsByJson(post.getIngredient()));
        return postVo;
    }

    @Override
    public List<PostVo> getArticleByUserId(int id) {
        String data = redisClient.getString(PREFIX + id);
        List<PostVo> postVos;
        //先从缓存中获取
//        if (!StringUtils.isBlank(data)) {
//            System.out.println("redis");
//            postVos = JSONObject.parseObject(data, List.class);
//        } else {
        System.out.println("mysql");
        List<Post> posts = postMapper.selectByUserId(id);
//            System.out.println(posts.get(0).toString());
        postVos = posts.stream().map(post -> {
            List<Measure> measures = measureMapper.selectByPostId(post.getId());
            PostVo postVo = new PostVo(post, measures);
            postVo.setIngredients(getIngredientsByJson(post.getIngredient()));
            return postVo;
        }).collect(Collectors.toList());
        redisClient.setString(PREFIX + id, JSONObject.toJSONString(postVos), 60 * 60l);
//        }
        return postVos;
    }

    @Override
    public List<PostVo> getArticleByType(int type) {
        List<Post> posts = postMapper.selectByType(type);
        List<PostVo> postVos;
        postVos = posts.stream().map(post -> {
            List<Measure> measures = measureMapper.selectByPostId(post.getId());
            PostVo postVo = new PostVo(post, measures);
            postVo.setIngredients(getIngredientsByJson(post.getIngredient()));
            return postVo;
        }).collect(Collectors.toList());
        return postVos;
    }

    @Override
    public List<Post> getBriefs(int id, int limit) {
        String offset = redisClient.getString(String.valueOf(id));
//        Recommend.run(id);
        if (offset == null) {
            redisClient.setString(String.valueOf(id), String.valueOf(limit));
            offset = "0";
        }
        List<Post> posts = postMapper.selectBriefs(Integer.parseInt(offset), limit);

        if (posts.size() < limit || posts.get(limit - 1).getId() == 2) {
            redisClient.setString(String.valueOf(id), "0");
        } else {
            redisClient.setString(String.valueOf(id), String.valueOf(Integer.valueOf(offset) + limit));
        }
        return posts;
    }


    @Override
    public List<Post> getAllBriefs() {
        return postMapper.selectAllBriefs();
    }

    public List<Post> search(String name) {
        return postMapper.selectByTitle("%" + name + "%");
    }

    private List<Ingredient> getIngredientsByJson(String json) {
        Map<String, String> map = JSONObject.parseObject(json, Map.class);
        List<Ingredient> ingredientList = new ArrayList<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            Ingredient ingredients = new Ingredient();
            ingredients.setName(entry.getKey());
            ingredients.setAmount(entry.getValue());
            ingredientList.add(ingredients);
        }
        return ingredientList;
    }

    @Transactional
    public void deleteArticle(int id) {
        postMapper.deleteById(id);
        measureMapper.deleteByPostId(id);
        redisClient.deleteKey(PREFIX + id);
    }

    @Override
    public List<Post> recommend(int userId) {
        String key = "recommend:" + userId + ":1";

        List<Post> posts = new ArrayList<>();

        // 使用ZSetOperations获取所有userId和score，并按分数降序排序
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet().rangeWithScores(key, 0, -1);

        // 将结果转换为按分数降序排列的列表
        List<ZSetOperations.TypedTuple<String>> sortedTuples = tuples.stream()
                .sorted((t1, t2) -> -t1.getScore().compareTo(t2.getScore()))
                .collect(Collectors.toList());

        // 遍历所有entityId和score
        for (ZSetOperations.TypedTuple<String> tuple : sortedTuples) {
            String postId = tuple.getValue();
            Double score = tuple.getScore();

            posts.add(postMapper.selectById(postId));
        }

        return posts;
    }

    @Override
    public List<Post> rank() {
        List<Post> posts = new ArrayList<>();

        // 使用SCAN命令进行模糊查询，*:entity:1:*的键
        Set<String> keys = redisTemplate.keys("*:entity:1:*");

        Map<String, Long> results = new HashMap<>();

        // 遍历所有匹配的键
        for (String key : keys) {
            // 提取itemId
            String[] parts = key.split(":");
            if (parts.length >= 4 && "entity".equals(parts[1]) && "1".equals(parts[2])) {
                String action = parts[0];
                String itemId = parts[3];

                switch (action) {
                    case "like":
                        if (results.containsKey(itemId)) {
                            results.put(itemId, results.get(itemId) + redisTemplate.opsForZSet().zCard(key) * 2);
                        } else {
                            results.put(itemId, redisTemplate.opsForZSet().zCard(key) * 2);
                        }
                        break;
                    case "collect":
                        if (results.containsKey(itemId)) {
                            results.put(itemId, results.get(itemId) + redisTemplate.opsForZSet().zCard(key) * 3);
                        } else {
                            results.put(itemId, redisTemplate.opsForZSet().zCard(key) * 3);
                        }
                        break;
                    case "coin":
                        if (results.containsKey(itemId)) {
                            results.put(itemId, results.get(itemId) + redisTemplate.opsForZSet().zCard(key) * 4);
                        } else {
                            results.put(itemId, redisTemplate.opsForZSet().zCard(key) * 4);
                        }
                        break;
                    case "share":
                        if (results.containsKey(itemId)) {
                            results.put(itemId, results.get(itemId) + redisTemplate.opsForZSet().zCard(key) * 5);
                        } else {
                            results.put(itemId, redisTemplate.opsForZSet().zCard(key) * 5);
                        }
                        break;
                    case "click":
                        if (results.containsKey(itemId)) {
                            results.put(itemId, results.get(itemId) + redisTemplate.opsForZSet().zCard(key) * 1);
                        } else {
                            results.put(itemId, redisTemplate.opsForZSet().zCard(key) * 1);
                        }
                        break;
                    default:
                        // 可选：处理未知action的情况
                        break;
                }

            }
        }
        // 步骤1：将HashMap的键值对复制到List<Map.Entry>中
        List<Map.Entry<String, Long>> entries = new ArrayList<>(results.entrySet());

        // 步骤2：对List<Map.Entry>按照值进行降序排序
        Collections.sort(entries, (o1, o2) -> {
            return Long.compare(o2.getValue(), o1.getValue()); // 降序排序
        });

        // 步骤3：遍历排序后的List<Map.Entry>，取出键
        for (Map.Entry<String, Long> entry : entries) {
            posts.add(postMapper.selectById(entry.getKey()));
        }
        return posts;
    }

}
