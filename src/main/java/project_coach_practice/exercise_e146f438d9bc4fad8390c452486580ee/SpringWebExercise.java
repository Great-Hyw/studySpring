/*
 * 练习契约（与下方代码框架配套）
 * # 用户创建接口
 *
 * 技术：Spring | 难度：基础
 *

 *
 * ## 验收清单
 * - [ ] 合法请求返回约定状态和数据
 * - [ ] 非法请求返回字段级错误
 * - [ ] 测试覆盖失败响应且无内部堆栈泄露
 * - [ ] 提供可重复运行的自动化测试，记录输入、断言和实际结果
 *
 * ## 难度约束
 * 先实现最小正确版本；写出失败示例与至少一个自动化测试。
 *
 * ## 提交证据
 * 记录测试命令、运行环境、断言、实际结果和剩余风险。静态线索不等于通过。
 *
 * ## 难度
 * 基础
 *
 * ## 学习路径
 * Spring → Web 与参数校验 → Controller 与统一异常处理
 * 题目 ID：spring-web
 *
 * 环境基线：按项目 Boot 版本；历史参考需迁移
 * 体系路线：容器/配置 → Web/持久化 → 事务/缓存 → 安全/消息/微服务
 *
 * ## 参数、返回值与边界
 *
 * ### 参数与含义
 * POST /practice/users，create(@Valid @RequestBody Create request)，Create含@NotBlank String name及@Email @NotBlank String email。
 *
 * ### 返回值
 * ResponseEntity<User>：201及User(long id,String name,String email)，ID内存自增；invalid返回400及字段→错误信息Map。
 *
 * ### 边界与错误处理
 * MVC校验失败按字段首个错误收集TreeMap；不trim、不持久化；Users.create直接Java调用不会自动执行MVC校验。未指定重复邮箱策略及业务长度上限。
 *
 * 未明确规定的额外输入类型、长度或业务上限，不作为本题隐含要求；以给定签名及源码中的校验为准。
 * * ## 场景与任务
 * 实现用户创建接口、DTO 参数校验和统一错误响应；不在 Controller 混入持久化逻辑。使用当前项目适用的校验 API。
 */
package project_coach_practice.exercise_e146f438d9bc4fad8390c452486580ee;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.TreeMap;

@RestController
@RequestMapping("/practice/users")
public class SpringWebExercise {
    private final Users users;

    public SpringWebExercise(Users users) {
        this.users = users;
    }

    @PostMapping
    public ResponseEntity<User> create(@Valid @RequestBody Create request) {

        return ResponseEntity.status(HttpStatus.CREATED).body( users.create(request));
    }

    public record Create(@NotBlank String name, @Email @NotBlank String email) {
    }

    public record User(long id, String name, String email) {
    }

    @Service
    public static class Users {
        private final java.util.concurrent.atomic.AtomicLong ids = new java.util.concurrent.atomic.AtomicLong();

        public User create(Create request) {
            return new User(ids.incrementAndGet(), request.name(), request.email());
        }
    }

    @RestControllerAdvice
    public static class Errors {
        @ExceptionHandler(MethodArgumentNotValidException.class)
        ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException error) {
            Map<String,String> errors=new TreeMap<>();
           for( var e: error.getBindingResult().getFieldErrors()){

               errors.putIfAbsent(e.getField(),
                e.getDefaultMessage());//putIfAbsent();value为null时加进去，非null不覆盖

           }
            return ResponseEntity.badRequest().body(errors);
        }
    }
}
