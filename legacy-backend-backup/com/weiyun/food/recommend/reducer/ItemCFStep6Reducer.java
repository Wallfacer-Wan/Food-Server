package com.weiyun.food.recommend.reducer;

import com.weiyun.food.config.RedisKeyUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import redis.clients.jedis.Jedis;

import java.io.IOException;
import java.util.Iterator;

public class ItemCFStep6Reducer extends Reducer<Text, Text, Text, Text> {
    private final Text rkey = new Text();
    private final Text rval = new Text();

    private Jedis jedis;

    @Override
    protected void setup(Context context) throws IOException, InterruptedException {
        jedis = new Jedis("localhost", 6379); // 连接Redis
    }

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
        String[] ss;
        StringBuffer sb = new StringBuffer();
        Iterator<Text> iterator = values.iterator();

        String s = iterator.next().toString();
        ss = StringUtils.split(key.toString(), ':');
        sb.append(s + ":" + ss[1]);

        recommend(Integer.parseInt(ss[0]), 1, Integer.parseInt(s), Integer.parseInt(ss[1]));

        while (iterator.hasNext()) {
            s = iterator.next().toString();
            ss = StringUtils.split(key.toString(), ':');
            sb.append(",").append(s + ":" + ss[1]);

            recommend(Integer.parseInt(ss[0]), 1, Integer.parseInt(s), Integer.parseInt(ss[1]));
        }
        rkey.set(ss[0]);
        rval.set(sb.toString());
        context.write(rkey, rval);
    }

    @Override
    protected void cleanup(Context context) throws IOException, InterruptedException {
        if (jedis != null) {
            jedis.close();
        } // 关闭连接
    }

    public void recommend(int userId, int entityType, int entityId, int score) {
        // 构建推荐键
        String recommendKey = RedisKeyUtil.getRecommendKey(userId, entityType);
        // 将实体ID和分数添加到有序集合中
        jedis.zadd(recommendKey, score, String.valueOf(entityId));
    }

}


