package com.ruoyi.system.service;

import com.ruoyi.system.domain.AiImageTask;
import java.util.List;

/**
 * AI 图像生成 Service 接口
 * 
 * @author ruoyi
 */
public interface IAiImageService 
{
    /**
     * 生成图片（同步调用）
     * 
     * @param userId   用户ID
     * @param prompt   提示词
     * @param model    模型名称（可选）
     * @param width    图片宽度（可选）
     * @param height   图片高度（可选）
     * @return 图片任务
     */
    AiImageTask generateImage(Long userId, String prompt, String model,
                              Integer width, Integer height);
    
    /**
     * 查询用户图片任务列表
     */
    List<AiImageTask> listTasks(Long userId, String status, Integer limit);
    
    /**
     * 查询任务详情
     */
    AiImageTask getTaskDetail(String taskId, Long userId);
    
    /**
     * 删除任务
     */
    int deleteTask(String taskId, Long userId);
}
