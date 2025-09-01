package com.tylin.workflow.service;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程控制服务类
 * 处理业务逻辑，如条件判断、多实例审批、角色权限校验等
 */
@Service
public class WorkflowControlService {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowControlService.class);

    private final FlowableService flowableService;
    private final RuntimeService runtimeService;
    private final TaskService taskService;

    public WorkflowControlService(FlowableService flowableService, RuntimeService runtimeService, TaskService taskService) {
        this.flowableService = flowableService;
        this.runtimeService = runtimeService;
        this.taskService = taskService;
    }

    /**
     * 启动审批流程（支持条件判断）
     * @param processKey 流程定义 Key
     * @param employee 申请人
     * @param manager 直接经理
     * @param amount 申请金额
     * @param role 申请人角色
     * @param approvers 审批人列表（用于多实例审批）
     * @return 流程实例
     */
    public ProcessInstance startApprovalProcess(String processKey, String employee, String manager, 
                                               Double amount, String role, List<String> approvers) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employee", employee);
        variables.put("manager", manager);
        variables.put("amount", amount);
        variables.put("role", role);
        variables.put("approvers", approvers);
        
        // 根据金额设置不同的审批路径
        if (amount > 500) {
            variables.put("needFinanceApproval", true);
            variables.put("financeApprover", "finance_manager");
        } else {
            variables.put("needFinanceApproval", false);
        }
        
        // 根据角色设置权限
        variables.put("hasManagerRole", "manager".equals(role));
        variables.put("hasFinanceRole", "finance".equals(role));
        
        logger.info("启动审批流程: employee={}, amount={}, role={}", employee, amount, role);
        return flowableService.startProcess(processKey, variables);
    }

    /**
     * 完成任务（支持角色权限校验）
     * @param taskId 任务ID
     * @param assignee 任务执行人
     * @param userRole 用户角色
     * @param approved 是否同意
     * @param comment 审批意见
     */
    public void completeTaskWithRoleCheck(String taskId, String assignee, String userRole, 
                                        boolean approved, String comment) {
        // 获取任务信息
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }
        
        // 检查任务执行人
        if (!assignee.equals(task.getAssignee())) {
            throw new RuntimeException("任务执行人不匹配: 期望=" + assignee + ", 实际=" + task.getAssignee());
        }
        
        // 获取流程变量
        String requiredRole = (String) runtimeService.getVariable(task.getProcessInstanceId(), "requiredRole");
        
        // 角色权限校验
        if (requiredRole != null && !userRole.equals(requiredRole)) {
            throw new RuntimeException("角色权限不足: 需要=" + requiredRole + ", 当前=" + userRole);
        }
        
        // 设置任务变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("comment", comment);
        variables.put("approver", assignee);
        variables.put("approvalTime", System.currentTimeMillis());
        
        // 完成任务
        flowableService.completeTask(taskId, variables);
        
        logger.info("任务完成: taskId={}, assignee={}, role={}, approved={}", 
                   taskId, assignee, userRole, approved);
    }

    /**
     * 处理多实例审批
     * @param processInstanceId 流程实例ID
     * @param assignee 审批人
     * @param approved 是否同意
     * @param comment 审批意见
     */
    public void handleMultiInstanceApproval(String processInstanceId, String assignee, 
                                          boolean approved, String comment) {
        // 查询当前用户的任务
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .taskAssignee(assignee)
                .list();
        
        if (tasks.isEmpty()) {
            throw new RuntimeException("用户没有待审批的任务: " + assignee);
        }
        
        Task task = tasks.get(0);
        
        // 设置任务变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("comment", comment);
        variables.put("approver", assignee);
        variables.put("approvalTime", System.currentTimeMillis());
        
        // 如果是拒绝，直接结束流程
        if (!approved) {
            variables.put("rejected", true);
            variables.put("rejectReason", comment);
        }
        
        // 完成任务
        flowableService.completeTask(task.getId(), variables);
        
        logger.info("多实例审批完成: processInstanceId={}, assignee={}, approved={}", 
                   processInstanceId, assignee, approved);
    }

    /**
     * 获取用户的待办任务（支持角色过滤）
     * @param assignee 用户ID
     * @param userRole 用户角色
     * @return 任务列表
     */
    public List<Task> getUserTasks(String assignee, String userRole) {
        // 查询直接分配给用户的任务
        List<Task> directTasks = flowableService.getTasksByAssignee(assignee);
        
        // 查询用户所在候选组的任务
        List<Task> groupTasks = flowableService.getTasksByCandidateGroup(userRole);
        
        // 合并任务列表
        directTasks.addAll(groupTasks);
        
        return directTasks;
    }

    /**
     * 获取流程状态信息
     * @param processInstanceId 流程实例ID
     * @return 流程状态信息
     */
    public Map<String, Object> getProcessStatus(String processInstanceId) {
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
        
        Map<String, Object> status = new HashMap<>();
        
        if (processInstance != null) {
            status.put("processInstanceId", processInstanceId);
            status.put("processDefinitionId", processInstance.getProcessDefinitionId());
            status.put("businessKey", processInstance.getBusinessKey());
            status.put("suspended", processInstance.isSuspended());
            
            // 获取流程变量
            status.put("employee", runtimeService.getVariable(processInstanceId, "employee"));
            status.put("amount", runtimeService.getVariable(processInstanceId, "amount"));
            status.put("approved", runtimeService.getVariable(processInstanceId, "approved"));
            
            // 获取当前任务
            List<Task> tasks = flowableService.getTasksByProcessInstanceId(processInstanceId);
            status.put("currentTasks", tasks);
        } else {
            status.put("status", "COMPLETED");
        }
        
        return status;
    }

    /**
     * 示例：启动一个完整的审批流程
     */
    public void startCompleteApprovalExample() {
        try {
            // 1. 部署流程
            flowableService.deployProcess("processes/approval-process.bpmn20.xml");
            
            // 2. 启动流程（金额大于500，需要财务审批）
            List<String> approvers = Arrays.asList("manager1", "manager2", "manager3");
            ProcessInstance processInstance = startApprovalProcess(
                "approvalProcess", 
                "张三", 
                "李经理", 
                1000.0, 
                "employee", 
                approvers
            );
            
            logger.info("完整审批流程示例启动成功: {}", processInstance.getId());
            
        } catch (Exception e) {
            logger.error("完整审批流程示例启动失败", e);
        }
    }
}
