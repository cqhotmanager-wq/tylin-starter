package com.chunyuw.workflow.service;

import org.flowable.engine.ProcessEngine;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Flowable 服务封装类
 */
@Service
public class FlowableService {

    private static final Logger logger = LoggerFactory.getLogger(FlowableService.class);

    private final ProcessEngine processEngine;
    private final RepositoryService repositoryService;
    private final RuntimeService runtimeService;
    private final TaskService taskService;

    public FlowableService(ProcessEngine processEngine) {
        this.processEngine = processEngine;
        this.repositoryService = processEngine.getRepositoryService();
        this.runtimeService = processEngine.getRuntimeService();
        this.taskService = processEngine.getTaskService();
    }

    /**
     * 部署流程定义
     *
     * @param resourceName 资源名称（classpath 下的 bpmn20.xml 文件）
     * @return 部署对象
     */
    public Deployment deployProcess(String resourceName) {
        try {
            Deployment deployment = repositoryService.createDeployment()
                    .addClasspathResource(resourceName)
                    .name("流程部署")
                    .deploy();

            logger.info("流程部署成功: {}, 部署ID: {}", resourceName, deployment.getId());
            return deployment;
        } catch (Exception e) {
            logger.error("流程部署失败: {}", resourceName, e);
            throw new RuntimeException("流程部署失败", e);
        }
    }

    /**
     * 启动流程实例
     *
     * @param processKey 流程定义 Key
     * @param variables  流程变量
     * @return 流程实例
     */
    public ProcessInstance startProcess(String processKey, Map<String, Object> variables) {
        try {
            ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(processKey, variables);
            logger.info("流程启动成功: {}, 流程实例ID: {}", processKey, processInstance.getId());
            return processInstance;
        } catch (Exception e) {
            logger.error("流程启动失败: {}", processKey, e);
            throw new RuntimeException("流程启动失败", e);
        }
    }

    /**
     * 启动流程实例（重载方法，无变量）
     *
     * @param processKey 流程定义 Key
     * @return 流程实例
     */
    public ProcessInstance startProcess(String processKey) {
        return startProcess(processKey, new HashMap<>());
    }

    /**
     * 根据 assignee 查询任务
     *
     * @param assignee 任务负责人
     * @return 任务列表
     */
    public List<Task> getTasksByAssignee(String assignee) {
        return taskService.createTaskQuery()
                .taskAssignee(assignee)
                .list();
    }

    /**
     * 根据候选组查询任务
     *
     * @param candidateGroup 候选组
     * @return 任务列表
     */
    public List<Task> getTasksByCandidateGroup(String candidateGroup) {
        return taskService.createTaskQuery()
                .taskCandidateGroup(candidateGroup)
                .list();
    }

    /**
     * 根据流程实例ID查询任务
     *
     * @param processInstanceId 流程实例ID
     * @return 任务列表
     */
    public List<Task> getTasksByProcessInstanceId(String processInstanceId) {
        return taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .list();
    }

    /**
     * 完成任务
     *
     * @param taskId    任务ID
     * @param variables 任务变量
     */
    public void completeTask(String taskId, Map<String, Object> variables) {
        try {
            taskService.complete(taskId, variables);
            logger.info("任务完成成功: {}", taskId);
        } catch (Exception e) {
            logger.error("任务完成失败: {}", taskId, e);
            throw new RuntimeException("任务完成失败", e);
        }
    }

    /**
     * 完成任务（重载方法，无变量）
     *
     * @param taskId 任务ID
     */
    public void completeTask(String taskId) {
        completeTask(taskId, new HashMap<>());
    }

    /**
     * 获取流程变量
     *
     * @param processInstanceId 流程实例ID
     * @param variableName      变量名
     * @return 变量值
     */
    public Object getProcessVariable(String processInstanceId, String variableName) {
        return runtimeService.getVariable(processInstanceId, variableName);
    }

    /**
     * 设置流程变量
     *
     * @param processInstanceId 流程实例ID
     * @param variableName      变量名
     * @param value             变量值
     */
    public void setProcessVariable(String processInstanceId, String variableName, Object value) {
        runtimeService.setVariable(processInstanceId, variableName, value);
        logger.info("设置流程变量成功: {} = {}", variableName, value);
    }

    /**
     * 获取任务变量
     *
     * @param taskId       任务ID
     * @param variableName 变量名
     * @return 变量值
     */
    public Object getTaskVariable(String taskId, String variableName) {
        return taskService.getVariable(taskId, variableName);
    }

    /**
     * 设置任务变量
     *
     * @param taskId       任务ID
     * @param variableName 变量名
     * @param value        变量值
     */
    public void setTaskVariable(String taskId, String variableName, Object value) {
        taskService.setVariable(taskId, variableName, value);
        logger.info("设置任务变量成功: {} = {}", variableName, value);
    }

    /**
     * 获取流程定义
     *
     * @param processKey 流程定义 Key
     * @return 流程定义
     */
    public ProcessDefinition getProcessDefinition(String processKey) {
        return repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(processKey)
                .latestVersion()
                .singleResult();
    }

    /**
     * 删除流程实例
     *
     * @param processInstanceId 流程实例ID
     * @param deleteReason      删除原因
     */
    public void deleteProcessInstance(String processInstanceId, String deleteReason) {
        runtimeService.deleteProcessInstance(processInstanceId, deleteReason);
        logger.info("删除流程实例成功: {}", processInstanceId);
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId 流程实例ID
     */
    public void suspendProcessInstance(String processInstanceId) {
        runtimeService.suspendProcessInstanceById(processInstanceId);
        logger.info("挂起流程实例成功: {}", processInstanceId);
    }

    /**
     * 激活流程实例
     *
     * @param processInstanceId 流程实例ID
     */
    public void activateProcessInstance(String processInstanceId) {
        runtimeService.activateProcessInstanceById(processInstanceId);
        logger.info("激活流程实例成功: {}", processInstanceId);
    }
}
