package com.ruoyi.system.domain;

import java.util.Date;

/**
 * AI 图像生成任务实体
 * 对应数据库表 ai_image_task
 * 
 * @author ruoyi
 */
public class AiImageTask 
{
    /** 任务ID（UUID） */
    private String id;
    
    /** 用户ID */
    private Long userId;
    
    /** 提示词 */
    private String prompt;
    
    /** 反向提示词 */
    private String negativePrompt;
    
    /** 使用模型 */
    private String model;
    
    /** 图片宽度 */
    private Integer width;
    
    /** 图片高度 */
    private Integer height;
    
    /** 状态：PENDING/RUNNING/COMPLETED/FAILED */
    private String status;
    
    /** 生成图片URL */
    private String imageUrl;
    
    /** 错误信息 */
    private String errorMsg;
    
    /** 消耗token数 */
    private Integer tokens;
    
    /** 创建者 */
    private String createBy;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getPrompt()
    {
        return prompt;
    }

    public void setPrompt(String prompt)
    {
        this.prompt = prompt;
    }

    public String getNegativePrompt()
    {
        return negativePrompt;
    }

    public void setNegativePrompt(String negativePrompt)
    {
        this.negativePrompt = negativePrompt;
    }

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public Integer getWidth()
    {
        return width;
    }

    public void setWidth(Integer width)
    {
        this.width = width;
    }

    public Integer getHeight()
    {
        return height;
    }

    public void setHeight(Integer height)
    {
        this.height = height;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getImageUrl()
    {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl)
    {
        this.imageUrl = imageUrl;
    }

    public String getErrorMsg()
    {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg)
    {
        this.errorMsg = errorMsg;
    }

    public Integer getTokens()
    {
        return tokens;
    }

    public void setTokens(Integer tokens)
    {
        this.tokens = tokens;
    }

    public String getCreateBy()
    {
        return createBy;
    }

    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }
}
