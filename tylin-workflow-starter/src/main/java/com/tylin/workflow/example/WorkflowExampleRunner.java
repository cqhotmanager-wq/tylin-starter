package com.tylin.workflow.example;

import com.tylin.workflow.service.FlowableService;
import com.tylin.workflow.service.WorkflowControlService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Flowable 使用示例
 * 演示流程部署、启动、任务查询、完成等功能
 */
@Component
public class WorkflowExampleRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowExampleRunner.class);

    private final FlowableService flowableService;
    private final WorkflowControlService workflowControlService;

    public WorkflowExampleRunner(FlowableService flowableService, WorkflowControlService workflowControlService) {
        this.flowableService = flowableService;
        this.workflowControlService = workflowControlService;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始执行 Flowable 示例...");
        
        try {
            // 示例1：基础流程操作
            basicFlowExample();
            
            // 示例2：条件判断流程
            conditionalFlowExample();
            
            // 示例3：多实例审批流程
            multiInstanceApprovalExample();
            
            // 示例4：角色权限校验
            roleBasedApprovalExample();
            
            logger.info("Flowable 示例执行完成");
            
        } catch (Exception e) {
            logger.error("Flowable 示例执行失败", e);
        }
    }

    /**
     * 示例1：基础流程操作
     */
    private void basicFlowExample() {
        logger.info("=== 示例1：基础流程操作 ===");
        
        try {
            // 1. 部署流程
            flowableService.deployProcess("processes/simple-process.bpmn20.xml");
            logger.info("流程部署成功");
            
            // 2. 启动流程
            Map<String, Object> variables = new HashMap<>();
            variables.put("employee", "张三");
            variables.put("amount", 300.0);
            
            ProcessInstance processInstance = flowableService.startProcess("simpleProcess", variables);
            logger.info("流程启动成功，实例ID: {}", processInstance.getId());
            
            // 3. 查询任务
            List<Task> tasks = flowableService.getTasksByAssignee("manager");
            logger.info("查询到 {} 个任务", tasks.size());
            
            // 4. 完成任务
            if (!tasks.isEmpty()) {
                Task task = tasks.get(0);
                Map<String, Object> taskVariables = new HashMap<>();
                taskVariables.put("approved", true);
                taskVariables.put("comment", "同意申请");
                
                flowableService.completeTask(task.getId(), taskVariables);
                logger.info("任务完成: {}", task.getId());
            }
            
        } catch (Exception e) {
            logger.error("基础流程操作示例失败", e);
        }
    }

    /**
     * 示例2：条件判断流程
     */
    private void conditionalFlowExample() {
        logger.info("=== 示例2：条件判断流程 ===");
        
        try {
            // 1. 部署流程
            flowableService.deployProcess("processes/conditional-process.bpmn20.xml");
            logger.info("条件判断流程部署成功");
            
            // 2. 启动小金额流程（不需要财务审批）
            ProcessInstance smallAmountProcess = workflowControlService.startApprovalProcess(
                "conditionalProcess", 
                "李四", 
                "王经理", 
                300.0, 
                "employee", 
                Arrays.asList("manager1")
            );
            logger.info("小金额流程启动成功: {}", smallAmountProcess.getId());
            
            // 3. 启动大金额流程（需要财务审批）
            ProcessInstance largeAmountProcess = workflowControlService.startApprovalProcess(
                "conditionalProcess", 
                "赵五", 
                "张经理", 
                1000.0, 
                "employee", 
                Arrays.asList("manager1", "manager2")
            );
            logger.info("大金额流程启动成功: {}", largeAmountProcess.getId());
            
            // 4. 查询不同角色的任务
            List<Task> managerTasks = flowableService.getTasksByAssignee("manager1");
            List<Task> financeTasks = flowableService.getTasksByAssignee("finance_manager");
            
            logger.info("经理任务数量: {}, 财务任务数量: {}", managerTasks.size(), financeTasks.size());
            
        } catch (Exception e) {
            logger.error("条件判断流程示例失败", e);
        }
    }

    /**
     * 示例3：多实例审批流程
     */
    private void multiInstanceApprovalExample() {
        logger.info("=== 示例3：多实例审批流程 ===");
        
        try {
            // 1. 部署流程
            flowableService.deployProcess("processes/multi-instance-process.bpmn20.xml");
            logger.info("多实例审批流程部署成功");
            
            // 2. 启动多实例审批流程
            List<String> approvers = Arrays.asList("approver1", "approver2", "approver3");
            ProcessInstance processInstance = workflowControlService.startApprovalProcess(
                "multiInstanceProcess", 
                "孙六", 
                "陈经理", 
                800.0, 
                "employee", 
                approvers
            );
            logger.info("多实例审批流程启动成功: {}", processInstance.getId());
            
            // 3. 模拟多个审批人完成任务
            for (String approver : approvers) {
                List<Task> userTasks = workflowControlService.getUserTasks(approver, "approver");
                if (!userTasks.isEmpty()) {
                    workflowControlService.handleMultiInstanceApproval(
                        processInstance.getId(), 
                        approver, 
                        true, 
                        approver + " 同意申请"
                    );
                    logger.info("审批人 {} 完成任务", approver);
                }
            }
            
        } catch (Exception e) {
            logger.error("多实例审批流程示例失败", e);
        }
    }

    /**
     * 示例4：角色权限校验
     */
    private void roleBasedApprovalExample() {
        logger.info("=== 示例4：角色权限校验 ===");
        
        try {
            // 1. 部署流程
            flowableService.deployProcess("processes/role-based-process.bpmn20.xml");
            logger.info("角色权限流程部署成功");
            
            // 2. 启动需要特定角色的流程
            ProcessInstance processInstance = workflowControlService.startApprovalProcess(
                "roleBasedProcess", 
                "周七", 
                "刘经理", 
                1500.0, 
                "employee", 
                Arrays.asList("senior_manager")
            );
            logger.info("角色权限流程启动成功: {}", processInstance.getId());
            
            // 3. 设置流程变量，指定需要的角色
            flowableService.setProcessVariable(processInstance.getId(), "requiredRole", "senior_manager");
            
            // 4. 尝试用错误角色完成任务（应该失败）
            List<Task> tasks = flowableService.getTasksByAssignee("senior_manager");
            if (!tasks.isEmpty()) {
                try {
                    workflowControlService.completeTaskWithRoleCheck(
                        tasks.get(0).getId(), 
                        "senior_manager", 
                        "manager", // 错误的角色
                        true, 
                        "同意申请"
                    );
                } catch (Exception e) {
                    logger.info("角色权限校验生效，错误角色无法完成任务: {}", e.getMessage());
                }
                
                // 5. 用正确角色完成任务
                workflowControlService.completeTaskWithRoleCheck(
                    tasks.get(0).getId(), 
                    "senior_manager", 
                    "senior_manager", // 正确的角色
                    true, 
                    "同意申请"
                );
                logger.info("正确角色完成任务成功");
            }
            
        } catch (Exception e) {
            logger.error("角色权限校验示例失败", e);
        }
    }

    /**
     * 示例5：流程变量操作
     */
    private void processVariableExample() {
        logger.info("=== 示例5：流程变量操作 ===");
        
        try {
            // 1. 启动流程
            ProcessInstance processInstance = flowableService.startProcess("simpleProcess");
            logger.info("流程启动成功: {}", processInstance.getId());
            
            // 2. 设置流程变量
            flowableService.setProcessVariable(processInstance.getId(), "customVariable", "自定义值");
            flowableService.setProcessVariable(processInstance.getId(), "numberVariable", 123);
            flowableService.setProcessVariable(processInstance.getId(), "booleanVariable", true);
            
            // 3. 获取流程变量
            Object customValue = flowableService.getProcessVariable(processInstance.getId(), "customVariable");
            Object numberValue = flowableService.getProcessVariable(processInstance.getId(), "numberVariable");
            Object booleanValue = flowableService.getProcessVariable(processInstance.getId(), "booleanVariable");
            
            logger.info("流程变量: customVariable={}, numberVariable={}, booleanVariable={}", 
                       customValue, numberValue, booleanValue);
            
            // 4. 获取流程状态
            Map<String, Object> status = workflowControlService.getProcessStatus(processInstance.getId());
            logger.info("流程状态: {}", status);
            
        } catch (Exception e) {
            logger.error("流程变量操作示例失败", e);
        }
    }
}
