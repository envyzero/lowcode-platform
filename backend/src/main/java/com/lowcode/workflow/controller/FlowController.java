package com.lowcode.workflow.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.workflow.service.FlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 工作流接口：启动流程 / 待办 / 历史 / 审批 / 驳回。
 * 演示流程：请假审批（提交 → 经理审批 → 人事会签 → 结束/驳回）。
 */
@RestController
@RequestMapping("/workflow")
public class FlowController {

    @Autowired
    private FlowService flowService;

    /** 启动请假流程 */
    @PostMapping("/leave/start")
    public ResultVo<Object> startLeave(@RequestBody Map<String, Object> body) {
        String businessKey = String.valueOf(body.get("businessKey"));
        Map<String, Object> variables = new java.util.HashMap<>();
        // 从请求体提取审批人：manager=部门经理，hrUsers=人事会签人列表
        variables.put("manager", String.valueOf(body.get("manager")));
        variables.put("hrUsers", body.get("hrUsers"));
        String processInstanceId = flowService.start("leaveProcess", businessKey, variables);
        return ResultVo.ok(Map.of("processInstanceId", processInstanceId));
    }

    /** 我的待办 */
    @GetMapping("/todo")
    public ResultVo<List<Map<String, Object>>> todo() {
        return ResultVo.ok(flowService.todoList());
    }

    /** 我参与的流程 */
    @GetMapping("/history")
    public ResultVo<List<Map<String, Object>>> history() {
        return ResultVo.ok(flowService.history());
    }

    /** 审批通过 */
    @PostMapping("/approve")
    public ResultVo<Void> approve(@RequestBody Map<String, String> body) {
        flowService.approve(body.get("taskId"), body.get("comment"));
        return ResultVo.ok();
    }

    /** 审批驳回 */
    @PostMapping("/reject")
    public ResultVo<Void> reject(@RequestBody Map<String, String> body) {
        flowService.reject(body.get("taskId"), body.get("comment"));
        return ResultVo.ok();
    }
}