/*
 * 练习契约（与下方代码框架配套）
 * # 不泄露参数的操作日志
 *
 * 技术：Spring | 难度：基础
 *
 * ## 场景与任务
 * 用注解和切面记录操作名称、耗时和成功失败，不记录密码与令牌；异常继续向调用方传播，分析代理自调用边界。
 *
 * 参考：SpringAll / 07.Spring-Boot-AOP-Log
 * https://github.com/wuyouzhuguli/SpringAll/tree/614d2578d9495acf53cc02f2dee9c6131cc5e51a/07.Spring-Boot-AOP-Log
 * 题目为根据参考主题原创的练习，不是仓库原测试或答案。参考快照含 Boot 1.x/2.x 历史示例；按你的项目版本选择 API、依赖和安全配置。不要照搬旧依赖、口令、HTTP 仓库或已废弃的安全配置。
 *
 * ## 验收清单
 * - [ ] 正常和异常调用均有恰当日志
 * - [ ] 异常不被切面吞掉
 * - [ ] 敏感参数和返回内容不直接输出
 * - [ ] 提供可重复测试和实际结果，不把应用启动成功当成功能验收通过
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
 * Spring → AOP 与代理 → 操作日志切面
 * 题目 ID：springall-aop
 *
 * 环境基线：按项目 Boot 版本；历史参考需迁移
 * 体系路线：容器/配置 → Web/持久化 → 事务/缓存 → 安全/消息/微服务
 *
 * ## 参数、返回值与边界
 *
 * ### 参数与含义
 * observe(ProceedingJoinPoint call,Operation operation) throws Throwable：连接点与@Operation(String value)注解。
 *
 * ### 返回值
 * Object：原方法返回值原样返回（含null）。
 *
 * ### 边界与错误处理
 * proceed异常原样传播，finally记录固定操作名、成功标志与纳秒耗时，不记录参数/返回值；依赖容器代理，自调用不经过切面。null参数未定义业务校验，日志系统失败没有另行隔离。
 *
 * 未明确规定的额外输入类型、长度或业务上限，不作为本题隐含要求；以给定签名及源码中的校验为准。
 *
 */
package project_coach_practice.exercise_63b8ca332f71480ba1983a2ba36addfa;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.slf4j.*;

@Aspect
@Component
public class SpringallAopExercise {
    @Around("@annotation(operation)")
    public Object observe(ProceedingJoinPoint call, Operation operation) throws Throwable {
       long start= System.nanoTime();
       try {
         return call.proceed();
       }finally {
           log.info(operation.value()+"耗时："+ TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start));
       }
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Operation {
        String value();
    }
}
