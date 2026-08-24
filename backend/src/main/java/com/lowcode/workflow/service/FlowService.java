package com.lowcode.workflow.service;

import com.lowcode.common.exception.BizException;
import com.lowcode.security.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流服务：封装 Flowable 引擎调用。
 *
 * 设计要点：
 * 1. businessKey 与业务解耦——流程只存 businessKey（如"请假单ID"），
 *    业务数据仍由业务模块自己管理，符合"流程引擎只管流程"的单职责。
 * 2. 审批人通过流程变量注入（${manager} / ${hrUsers}），启动时动态指定，流程定义不写死。
 * 3. 会签用并行多实例：hrUsers 每人一个任务，全部完成才汇聚；
 *    任一人驳回 → 汇总变量 rejected=true → 退回申请人重填。
 */
@Slf4j
@Service
public class FlowService {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private HistoryService historyService;

    /** 启动流程，返回流程实例ID */
    public String start(String processKey, String businessKey, Map<String, Object> variables) {
        if (businessKey == null || businessKey.isBlank()) {
            throw new BizException("businessKey 不能为空");
        }
        variables.putIfAbsent("applyUser", SecurityUtils.getUsername());
        org.flowable.engine.runtime.ProcessInstance pi =
                runtimeService.startProcessInstanceByKey(processKey, businessKey, variables);
        return pi.getId();
    }

    /** 我的待办任务 */
    public List<Map<String, Object>> todoList() {
        String username = SecurityUtils.getUsername();
        List<Task> tasks = taskService.createTaskQuery()
                .taskAssignee(username)
                .orderByTaskCreateTime().desc()
                .list();
        return toTaskMaps(tasks);
    }

    /** 我参与的流程（历史） */
    public List<Map<String, Object>> history() {
        String username = SecurityUtils.getUsername();
        List<HistoricProcessInstance> list = historyService.createHistoricProcessInstanceQuery()
                .involvedUser(username)
                .orderByProcessInstanceStartTime().desc()
                .list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (HistoricProcessInstance hpi : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("processInstanceId", hpi.getId());
            m.put("processDefinitionName", hpi.getProcessDefinitionName());
            m.put("businessKey", hpi.getBusinessKey());
            m.put("startTime", hpi.getStartTime());
            m.put("endTime", hpi.getEndTime());
            m.put("state", hpi.getEndTime() == null ? "进行中" : "已结束");
            result.add(m);
        }
        return result;
    }

    /** 审批通过 */
    public void approve(String taskId, String comment) {
        completeTask(taskId, true, comment);
    }

    /** 审批驳回 */
    public void reject(String taskId, String comment) {
        completeTask(taskId, false, comment);
    }

    private void completeTask(String taskId, boolean approved, String comment) {
        Task task = taskService.createTaskQuery().taskId(taskId)
                .taskAssignee(SecurityUtils.getUsername()).singleResult();
        if (task == null) {
            throw new BizException("任务不存在或不是您的待办");
        }
        String processInstanceId = task.getProcessInstanceId();

        // 读取流程现有变量，做汇总判断（会签：任一驳回则 rejected=true）
        Map<String, Object> vars = new HashMap<>();
        Object existingRejected = runtimeService.getVariable(processInstanceId, "rejected");
        if (!approved || Boolean.TRUE.equals(existingRejected)) {
            vars.put("rejected", true);
        }
        // 申请人重新提交（applyTask）时重置驳回标记，避免上一轮 rejected 残留导致流程死循环
        if ("applyTask".equals(task.getTaskDefinitionKey()) && approved) {
            vars.put("rejected", false);
        }
        vars.put("approved", approved);
        vars.put("comment", comment);

        taskService.addComment(taskId, processInstanceId, comment);
        taskService.complete(taskId, vars);
    }

    private List<Map<String, Object>> toTaskMaps(List<Task> tasks) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Task t : tasks) {
            Map<String, Object> m = new HashMap<>();
            m.put("taskId", t.getId());
            m.put("taskName", t.getName());
            m.put("processInstanceId", t.getProcessInstanceId());
            org.flowable.engine.runtime.ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(t.getProcessInstanceId()).singleResult();
            m.put("businessKey", pi == null ? null : pi.getBusinessKey());
            m.put("createTime", t.getCreateTime());
            result.add(m);
        }
        return result;
    }
}