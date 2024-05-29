package com.weiyun.food.hadoop.entity;

import org.apache.hadoop.io.Writable;
import org.apache.hadoop.mapreduce.lib.db.DBWritable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-11-26 09:47
 **/
public class UserlogsWritable implements DBWritable, Writable {
    private int id;
    private int userId;
    private int postType;
    private Date viewTime;
    private int prefer;
    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(id);
        dataOutput.writeInt(userId);
        dataOutput.writeInt(postType);
        dataOutput.writeUTF(viewTime.toString());
        dataOutput.writeInt(prefer);
    }

    @Override
    public void readFields(DataInput dataInput) throws IOException {
        this.id = dataInput.readInt();
        this.userId = dataInput.readInt();
        this.postType = dataInput.readInt();
        this.viewTime = new Date(dataInput.readLine());
        this.prefer = dataInput.readInt();
    }
    @Override
    public void write(PreparedStatement preparedStatement) throws SQLException {
        preparedStatement.setInt(1,userId);
    }

    @Override
    public void readFields(ResultSet resultSet) throws SQLException {
        this.id = resultSet.getInt(1);
        this.userId = resultSet.getInt(2);
        this.postType = resultSet.getInt(3);
        this.viewTime = resultSet.getDate(4);
        this.prefer = resultSet.getInt(5);

    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPostType() {
        return postType;
    }

    public void setPostId(int postId) {
        this.postType = postId;
    }

    public Date getViewTime() {
        return viewTime;
    }

    public void setViewTime(Date viewTime) {
        this.viewTime = viewTime;
    }

    public int getPrefer() {
        return prefer;
    }

    public void setPrefer(int prefer) {
        this.prefer = prefer;
    }

}
