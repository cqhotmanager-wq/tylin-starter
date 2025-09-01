package com.tylin.workflow.test;

import com.tylin.workflow.service.FlowableService;
import com.tylin.workflow.service.WorkflowControlService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Flowable 功能测试类
 */
@SpringBootTest
@ActiveProfiles("workflow-example")
public class WorkflowTest {

    @Autowired
    private FlowableService flowableService;

    @Autowired
    private WorkflowControlService workflowControlService;

    @Test
    public void testBasicFlow() {
        // 1. 部署流程
        flowableService.deployProcess("processes/simple-process.bpmn20.xml");
        
        // 2. 启动流程
        ProcessInstance processInstance = flowableService.startProcess("simpleProcess");
        assertNotNull(processInstance);
        assertNotNull(processInstance.getId());
        
        // 3. 查询任务
        List<Task> tasks = flowableService.getTasksByAssignee("manager");
        assertEquals(1, tasks.size());
        
        // 4. 完成任务
        Task task = tasks.get(0);
        flowableService.completeTask(task.getId());
        
        // 5. 验证流程完成
        List<Task> remainingTasks = flowableService.getTasksByAssignee("manager");
        assertEquals(0, remainingTasks.size());
    }

    @Test
    public void testConditionalFlow() {
        // 1. 部署流程
        flowableService.deployProcess("processes/conditional-process.bpmn20.xml");
        
        // 2. 启动小金额流程（不需要财务审批）
        ProcessInstance smallAmountProcess = workflowControlService.startApprovalProcess(
            "conditionalProcess", 
            "李四", 
            "王经理", 
            300.0, 
            "employee", 
            Arrays.asList("manager1")
        );
        
        // 3. 启动大金额流程（需要财务审批）
        ProcessInstance largeAmountProcess = workflowControlService.startApprovalProcess(
            "conditionalProcess", 
            "赵五", 
            "张经理", 
            1000.0, 
            "employee", 
            Arrays.asList("manager1", "manager2")
        );
        
        // 4. 验证小金额流程只有经理任务
        List<Task> smallAmountTasks = flowableService.getTasksByAssignee("manager1");
        assertEquals(2, smallAmountTasks.size()); // 两个流程的经理任务
        
        List<Task> financeTasks = flowableService.getTasksByAssignee("finance_manager");
        assertEquals(1, financeTasks.size()); // 只有大金额流程有财务任务
    }

    @Test
    public void testMultiInstanceApproval() {
        // 1. 部署流程
        flowableService.deployProcess("processes/multi-instance-process.bpmn20.xml");
        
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
        
        // 3. 验证生成了多个任务
        for (String approver : approvers) {
            List<Task> userTasks = workflowControlService.getUserTasks(approver, "approver");
            assertEquals(1, userTasks.size());
        }
        
        // 4. 完成所有任务
        for (String approver : approvers) {
            workflowControlService.handleMultiInstanceApproval(
                processInstance.getId(), 
                approver, 
                true, 
                approver + " 同意申请"
            );
        }
        
        // 5. 验证流程完成
        List<Task> remainingTasks = flowableService.getTasksByProcessInstanceId(processInstance.getId());
        assertEquals(0, remainingTasks.size());
    }

    @Test
    public void testRoleBasedApproval() {
        // 1. 部署流程
        flowableService.deployProcess("processes/role-based-process.bpmn20.xml");
        
        // 2. 启动需要特定角色的流程
        ProcessInstance processInstance = workflowControlService.startApprovalProcess(
            "roleBasedProcess", 
            "周七", 
            "刘经理", 
            1500.0, 
            "employee", 
            Arrays.asList("senior_manager")
        );
        
        // 3. 设置流程变量，指定需要的角色
        flowableService.setProcessVariable(processInstance.getId(), "requiredRole", "senior_manager");
        
        // 4. 尝试用错误角色完成任务（应该失败）
        List<Task> tasks = flowableService.getTasksByAssignee("senior_manager");
        assertFalse(tasks.isEmpty());
        
        try {
            workflowControlService.completeTaskWithRoleCheck(
                tasks.get(0).getId(), 
                "senior_manager", 
                "manager", // 错误的角色
                true, 
                "同意申请"
            );
            fail("应该抛出角色权限异常");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("角色权限不足"));
        }
        
        // 5. 用正确角色完成任务
        workflowControlService.completeTaskWithRoleCheck(
            tasks.get(0).getId(), 
            "senior_manager", 
            "senior_manager", // 正确的角色
            true, 
            "同意申请"
        );
    }

    @Test
    public void testProcessVariables() {
        // 1. 启动流程
        ProcessInstance processInstance = flowableService.startProcess("simpleProcess");
        
        // 2. 设置流程变量
        flowableService.setProcessVariable(processInstance.getId(), "customVariable", "自定义值");
        flowableService.setProcessVariable(processInstance.getId(), "numberVariable", 123);
        flowableService.setProcessVariable(processInstance.getId(), "booleanVariable", true);
        
        // 3. 获取流程变量
        Object customValue = flowableService.getProcessVariable(processInstance.getId(), "customVariable");
        Object numberValue = flowableService.getProcessVariable(processInstance.getId(), "numberVariable");
        Object booleanValue = flowableService.getProcessVariable(processInstance.getId(), "booleanVariable");
        
        assertEquals("自定义值", customValue);
        assertEquals(123, numberValue);
        assertEquals(true, booleanValue);
        
        // 4. 获取流程状态
        Map<String, Object> status = workflowControlService.getProcessStatus(processInstance.getId());
        assertNotNull(status);
        assertNotNull(status.get("processInstanceId"));
    }
}
