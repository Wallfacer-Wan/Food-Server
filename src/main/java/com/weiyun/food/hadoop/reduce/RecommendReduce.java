package com.weiyun.food.hadoop.reduce;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.mapreduce.ReduceContext;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-11-26 10:21
 **/
public class RecommendReduce extends Reducer<IntWritable,IntWritable,IntWritable, DoubleWritable> {


    private DoubleWritable doubleWritable = new DoubleWritable();
    @Override
    protected void reduce(IntWritable key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
        int preferSum = 0;
        double num = 0;
        for (IntWritable val : values){
            num++;
            preferSum+=val.get();
        }
        double preferAvg = preferSum/num;
        doubleWritable.set(preferAvg);
        context.write(key,doubleWritable);
    }
}
