package com.chunyuw.doc.example;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Swagger 示例 Controller - 使用 SpringDoc OpenAPI
 * 展示如何使用 OpenAPI 3.0 注解
 *
 * @author reagan
 */
@RestController
@RequestMapping("/api/doc-example")
@Tag(name = "doc 示例", description = "OpenAPI 3.0 注解使用示例")
public class ApiDocExampleController {

    /**
     * 获取用户列表
     */
    @GetMapping
    @Operation(summary = "获取用户列表", description = "获取所有用户信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功获取用户列表",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = User.class),
                            examples = @ExampleObject(value = "[{\"id\":1,\"username\":\"john_doe\",\"email\":\"john@example.com\",\"age\":25}]"))),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public List<User> getUsers(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size) {

        List<User> users = new ArrayList<>();
        users.add(new User(1L, "john_doe", "john@example.com", 25));
        users.add(new User(2L, "jane_smith", "jane@example.com", 30));
        return users;
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取用户", description = "根据用户ID获取用户详细信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功获取用户信息",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public User getUserById(
            @Parameter(description = "用户ID", required = true, example = "1") @PathVariable Long id) {

        return new User(id, "john_doe", "john@example.com", 25);
    }

    /**
     * 创建用户
     */
    @PostMapping
    @Operation(summary = "创建用户", description = "创建新用户")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "用户创建成功",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public User createUser(
            @Parameter(description = "用户信息", required = true) @RequestBody User user) {

        user.setId(System.currentTimeMillis());
        return user;
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新用户", description = "更新指定用户的信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "用户更新成功",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public User updateUser(
            @Parameter(description = "用户ID", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "用户信息", required = true) @RequestBody User user) {

        user.setId(id);
        return user;
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除指定用户")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "用户删除成功"),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public void deleteUser(
            @Parameter(description = "用户ID", required = true, example = "1") @PathVariable Long id) {
        // 删除用户逻辑
    }

    /**
     * 搜索用户
     */
    @GetMapping("/search")
    @Operation(summary = "搜索用户", description = "根据条件搜索用户")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "搜索成功",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "搜索参数错误"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public List<User> searchUsers(
            @Parameter(description = "用户名关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "最小年龄") @RequestParam(required = false) Integer minAge,
            @Parameter(description = "最大年龄") @RequestParam(required = false) Integer maxAge) {

        List<User> users = new ArrayList<>();
        users.add(new User(1L, "john_doe", "john@example.com", 25));
        return users;
    }

    /**
     * 隐藏的接口（不会在 Swagger 文档中显示）
     */
    @GetMapping("/hidden")
    @Hidden
    public String hiddenEndpoint() {
        return "This endpoint is hidden from Swagger documentation";
    }

    /**
     * 示例用户实体
     */
    @Schema(description = "用户信息")
    public static class User {
        @Schema(description = "用户ID", example = "1")
        private Long id;

        @Schema(description = "用户名", required = true, example = "john_doe")
        private String username;

        @Schema(description = "邮箱", example = "john@example.com")
        private String email;

        @Schema(description = "年龄", example = "25")
        private Integer age;

        // 构造函数
        public User() {
        }

        public User(Long id, String username, String email, Integer age) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.age = age;
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }
    }
}
