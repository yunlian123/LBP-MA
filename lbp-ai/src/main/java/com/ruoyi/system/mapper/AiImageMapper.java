package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.AiImageTask;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * AI 图像生成数据访问层
 * 
 * @author ruoyi
 */
public interface AiImageMapper 
{
    /**
     * 新增图片任务
     */
    int insertImageTask(AiImageTask task);
    
    /**
     * 更新任务状态
     */
    int updateTaskStatus(@Param("id") String id, 
                         @Param("status") String status);
    
    /**
     * 更新任务结果
     */
    int updateTaskResult(AiImageTask task);
    
    /**
     * 查询用户任务列表（按时间倒序）
     */
    List<AiImageTask> selectTasksByUserId(@Param("userId") Long userId,
                                          @Param("status") String status,
                                          @Param("limit") Integer limit);
    
    /**
     * 查询单个任务详情
     */
    AiImageTask selectTaskById(@Param("id") String id, 
                               @Param("userId") Long userId);
    
    /**
     * 删除任务
     */
    int deleteTask(@Param("id") String id, 
                   @Param("userId") Long userId);
}
