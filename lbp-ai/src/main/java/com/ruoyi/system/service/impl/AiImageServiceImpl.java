package com.ruoyi.system.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.ShiroUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.system.config.AiModelProperties;
import com.ruoyi.system.domain.AiImageTask;
import com.ruoyi.system.mapper.AiImageMapper;
import com.ruoyi.system.service.IAiImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 图像生成 Service 实现
 * 使用通义万相 DashScope 模型
 * 
 * @author ruoyi
 */
@Service
public class AiImageServiceImpl implements IAiImageService 
{
    private static final Logger log = LoggerFactory.getLogger(AiImageServiceImpl.class);

    @Autowired
    private AiImageMapper aiImageMapper;

    @Autowired
    private AiModelProperties aiModelProperties;

    @Override
    public AiImageTask generateImage(Long userId, String prompt, String model,
                                     Integer width, Integer height)
    {
        String taskId = IdUtils.fastSimpleUUID();
        String useModel = model != null ? model : aiModelProperties.getImageModel();
        int useWidth = width != null ? width : aiModelProperties.getImageWidth();
        int useHeight = height != null ? height : aiModelProperties.getImageHeight();
        
        // 创建任务记录
        AiImageTask task = new AiImageTask();
        task.setId(taskId);
        task.setUserId(userId);
        task.setPrompt(prompt);
        task.setModel(useModel);
        task.setWidth(useWidth);
        task.setHeight(useHeight);
        task.setCreateBy(ShiroUtils.getLoginName());
        aiImageMapper.insertImageTask(task);
        
        try {
            // 更新状态为运行中
            aiImageMapper.updateTaskStatus(taskId, "RUNNING");
            
            // 调用通义万相 API
            String imageUrl = callDashScopeImageAPI(prompt, useModel, useWidth, useHeight);
            
            // 更新任务结果
            AiImageTask result = new AiImageTask();
            result.setId(taskId);
            result.setImageUrl(imageUrl);
            result.setStatus("COMPLETED");
            result.setTokens(0); // 图像生成不计算 token
            aiImageMapper.updateTaskResult(result);
            
            log.info("图片生成成功: taskId={}, url={}", taskId, imageUrl);
            
        } catch (Exception e) {
            log.error("图片生成失败: taskId={}", taskId, e);
            
            AiImageTask result = new AiImageTask();
            result.setId(taskId);
            result.setStatus("FAILED");
            result.setErrorMsg(e.getMessage());
            aiImageMapper.updateTaskResult(result);
        }
        
        return aiImageMapper.selectTaskById(taskId, userId);
    }

    @Override
    public List<AiImageTask> listTasks(Long userId, String status, Integer limit)
    {
        return aiImageMapper.selectTasksByUserId(userId, status, limit != null ? limit : 20);
    }

    @Override
    public AiImageTask getTaskDetail(String taskId, Long userId)
    {
        return aiImageMapper.selectTaskById(taskId, userId);
    }

    @Override
    public int deleteTask(String taskId, Long userId)
    {
        return aiImageMapper.deleteTask(taskId, userId);
    }
    
    /**
     * 调用通义万相 DashScope API 生成图片
     */
    private String callDashScopeImageAPI(String prompt, String model, int width, int height) {
        RestTemplate restTemplate = new RestTemplate();
        
        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        
        Map<String, Object> input = new HashMap<>();
        input.put("prompt", prompt);
        requestBody.put("input", input);
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("size", width + "*" + height);
        requestBody.put("parameters", parameters);
        
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + aiModelProperties.getApiKey());
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        // 发送请求
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis";
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            JSONObject json = JSON.parseObject(response.getBody());
            JSONObject output = json.getJSONObject("output");
            
            if (output != null && output.containsKey("results")) {
                JSONArray results = output.getJSONArray("results");
                if (results != null && results.size() > 0) {
                    return results.getJSONObject(0).getString("url");
                }
            }
            
            // 检查是否有错误
            if (json.containsKey("message")) {
                throw new RuntimeException("API 错误: " + json.getString("message"));
            }
        }
        
        throw new RuntimeException("图片生成失败");
    }
}
