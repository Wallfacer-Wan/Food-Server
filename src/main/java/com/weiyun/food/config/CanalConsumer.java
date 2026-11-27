//package com.weiyun.food.config;
//
//import com.alibaba.fastjson.JSONObject;
//import com.weiyun.food.pojo.Post;
//import com.weiyun.food.service.ElasticsearchService;
//import org.apache.kafka.clients.consumer.ConsumerRecord;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.kafka.annotation.TopicPartition;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.Map;
//
//@Component
//public class CanalConsumer {
//    //日志记录
//    private static Logger log = LoggerFactory.getLogger(CanalConsumer.class);
//
//    @Autowired
//    private ElasticsearchService elasticsearchService;
//
//    //redis操作工具类
//    @Autowired
//    private RedisClient redisClient;
//
//    private String PREFIX = "article:";
//    private String ID = "id:";
//    private String USERID = "userId:";
//
//    @KafkaListener(topicPartitions = {@TopicPartition(topic = "article-topic", partitions = {"0"})}, groupId = "consumer-food")
//    public void partition1(ConsumerRecord<?, ?> record) {
//        receive(record);
//    }
//
//    @KafkaListener(topicPartitions = {@TopicPartition(topic = "article-topic", partitions = {"1"})}, groupId = "consumer-food")
//    public void partition2(ConsumerRecord<?, ?> record) {
//        receive(record);
//    }
//
//    @KafkaListener(topicPartitions = {@TopicPartition(topic = "article-topic", partitions = {"2"})}, groupId = "consumer-food")
//    public void partition3(ConsumerRecord<?, ?> record) {
//        receive(record);
//    }
//
//    private void receive(ConsumerRecord<?, ?> record) {
//        final String value = (String) record.value();
//        System.out.println("binlog:"+value);
//        CanalBean canalBean = JSONObject.parseObject(value, CanalBean.class);
//        String table = canalBean.getTable();
//        if ("post".equals(table)) {
//            List<Map<String, String>> data = canalBean.getData();
//            String type = canalBean.getType();
//            if ("INSERT".equals(type) || "UPDATE".equals(type)) {
//                for (Map<String,String> map : data) {
//                    String s = JSONObject.toJSONString(map);
//                    Post post = JSONObject.parseObject(s, Post.class);
//                    elasticsearchService.savePost(post);
//                }
//            }else if("DELETE".equals(type)){
//                for (Map<String,String> map : data) {
//                    elasticsearchService.deletePost(Integer.parseInt(map.get("id")));
//                }
//            }
//        }
//    }
//}
