
package com.weiyun.food.hadoop;

import com.weiyun.food.hadoop.entity.UserlogsWritable;
import com.weiyun.food.hadoop.mapper.RecommendMapper;
import com.weiyun.food.hadoop.reduce.RecommendReduce;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapred.lib.db.DBConfiguration;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.db.DBInputFormat;
import org.apache.hadoop.mapreduce.lib.db.DBOutputFormat;

import java.io.IOException;


public class Recommend {


    public static void run(Integer userId) {
        Configuration conf = new Configuration();
        if (userId == null) {
            System.err.println("args error");
            System.exit(2);
        }
        try {
            Job job = new Job(conf, "recommend");
            job.setJarByClass(Recommend.class);
            //关联mapper reducer
            job.setMapperClass(RecommendMapper.class);
            job.setReducerClass(RecommendReduce.class);
            //输出kv类型
            job.setOutputKeyClass(Text.class);
            job.setOutputValueClass(IntWritable.class);

            String driverclass = "com.mysql.jdbc.Driver";
            String url = "jdbc:mysql://120.79.220.182:3306/food";
            String username = "root";
            String passwd = "abc987";
            DBConfiguration.configureDB(job.getConfiguration(), driverclass, url, username, passwd);
//        FileInputFormat.setInputPaths(job,new Path("/home/201911621323lxj/sogou_500w_utf8"));
            DBInputFormat.setInput(job, UserlogsWritable.class, "select * from userlogs where user_id=" + userId, "select count(id) from userlogs where user_id = " + userId);
//        FileOutputFormat.setOutputPath(job,new Path("/home/201911621323lxj/out"));
            DBOutputFormat.setOutput(job, "post", "id", "title");
            System.exit(job.waitForCompletion(true) ? 0 : 1);
        } catch (IOException | InterruptedException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
