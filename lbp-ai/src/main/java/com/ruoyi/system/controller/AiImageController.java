package com.ruoyi.system.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.ShiroUtils;
import com.ruoyi.system.domain.AiImageTask;
import com.ruoyi.system.service.IAiImageService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 文生图 Controller
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/ai/image")
public class AiImageController extends BaseController
{
    @Autowired
    private IAiImageService aiImageService;

    @RequiresPermissions("ai:image:view")
    @GetMapping()
    public String image()
    {
        return "ai/image";
    }

    /**
     * 生成图片
     */
    @RequiresPermissions("ai:image:generate")
    @PostMapping("/generate")
    @ResponseBody
    public AjaxResult generate(@RequestParam String prompt,
                                @RequestParam(required = false) String model,
                                @RequestParam(required = false) Integer width,
                                @RequestParam(required = false) Integer height)
    {
        try {
            Long userId = ShiroUtils.getUserId();
            AiImageTask task = aiImageService.generateImage(userId, prompt, model, width, height);
            return success(task);
        } catch (Exception e) {
            logger.error("图片生成失败", e);
            return error("图片生成失败：" + e.getMessage());
        }
    }

    /**
     * 查询任务列表
     */
    @RequiresPermissions("ai:image:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(@RequestParam(required = false) String status,
                               @RequestParam(required = false, defaultValue = "20") Integer limit)
    {
        startPage();
        Long userId = ShiroUtils.getUserId();
        List<AiImageTask> list = aiImageService.listTasks(userId, status, limit);
        return getDataTable(list);
    }

    /**
     * 查询任务详情
     */
    @RequiresPermissions("ai:image:detail")
    @GetMapping("/detail/{taskId}")
    @ResponseBody
    public AjaxResult getDetail(@PathVariable String taskId)
    {
        Long userId = ShiroUtils.getUserId();
        AiImageTask task = aiImageService.getTaskDetail(taskId, userId);
        return success(task);
    }

    /**
     * 删除任务
     */
    @RequiresPermissions("ai:image:remove")
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(@RequestParam String taskId)
    {
        Long userId = ShiroUtils.getUserId();
        int result = aiImageService.deleteTask(taskId, userId);
        return toAjax(result);
    }
}
