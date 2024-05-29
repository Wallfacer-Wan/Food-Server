package com.weiyun.food.recommend.conts;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2024/5/26 - 12:07
 * @Version:v1.0
 */
import org.apache.hadoop.io.Writable;
import org.apache.hadoop.mapred.lib.db.DBWritable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
// 1.实现 DBWritable, Writable

public class RecommendDBWritable implements DBWritable, Writable {
    // 数据库的写入字段
    private Long id;
    private String name;

    // 写出字段
    private int userId;
    private int postId;
    private int score;

    // 2.反序列化所需要的空参构造
    public RecommendDBWritable(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    // 3.序列化
    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeLong(id);
        dataOutput.writeUTF(name);
        dataOutput.writeInt(userId);
        dataOutput.writeInt(postId);
        dataOutput.writeInt(score);
    }
    // 4.反序列化
    @Override
    public void readFields(DataInput dataInput) throws IOException {
        this.id = dataInput.readLong();
        this.name = dataInput.readUTF();
        this.userId = dataInput.readInt();
        this.postId = dataInput.readInt();
        this.score = dataInput.readInt();
    }

    // 5.从DB读取
    @Override
    public void readFields(ResultSet resultSet) throws SQLException {
        id = resultSet.getLong(1); // 1,2,3对应列的坐标，从1开始
        name = resultSet.getString(2);
    }
    // 6.写入数据库
    @Override
    public void write(PreparedStatement preparedStatement) throws SQLException {
        preparedStatement.setInt(1,userId);
        preparedStatement.setInt(2,postId);
        preparedStatement.setInt(3,score);
    }

    @Override
    public String toString() {
        return "RecommendDBWritable{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", userId=" + userId +
                ", postId=" + postId +
                ", score=" + score +
                '}';
    }
}

