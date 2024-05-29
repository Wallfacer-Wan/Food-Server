package com.weiyun.food.hadoop.mapper;

import com.weiyun.food.hadoop.entity.UserlogsWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-11-26 09:57
 **/
public class RecommendMapper extends Mapper<LongWritable,UserlogsWritable, IntWritable, IntWritable> {

    private  IntWritable k = new IntWritable();
    private IntWritable v = new IntWritable();
    @Override
    protected void map(LongWritable key, UserlogsWritable value, Context context) throws IOException, InterruptedException {
        int postId = value.getPostType();
        int prefer = value.getPrefer();
        k.set(postId);
        v.set(prefer);
        context.write(k,v);
    }
}
