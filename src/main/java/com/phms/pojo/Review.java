/*
package com.phms.pojo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import javax.validation.constraints.*;
import java.util.Date;

@Document(collection = "test") // MongoDB 中的集合名
public class Review {
    @Id
    private String id;

    private Long userId;     // 用户ID
    private String content;  // 评价内容
    private Date createTime; // 创建时间
    private Integer rating;  // 评分（例如1-5）

 
    public String getId() {
        return id;
    }
 
    public void setId(String id) {
        this.id = id;
    }

 
    public String getContent() {
        return content;
    }
 
    public void setContent(String content) {
        this.content = content;
    }
 
    public Integer getRating() {
        return rating;
    }
 
    public void setRating(Integer rating) {
        this.rating = rating;
    }
 
    public Date getCreateTime() {
        return createTime;
    }
 
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
 
    public Review() {}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}
}
*/