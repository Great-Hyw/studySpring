/*
 * 练习契约（与下方代码框架配套）
 * # 可替换通知组件
 *
 * 技术：Spring | 难度：基础
 *
 * ## 场景与任务
 * 在 Spring 项目中通过构造器注入通知接口，用配置选择不同实现，处理多 Bean 歧义。此题为原创基础示例，尚未映射 SpringAll 具体章节。
 *
 * ## 验收清单
 * - [ ] 容器能启动并选择预期实现
 * - [ ] 业务类不手动 new 依赖
 * - [ ] 缺失配置或歧义有明确行为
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
 * Spring → 容器与依赖注入 → 构造器注入与 Bean
 * 题目 ID：spring-ioc
 *
 * 环境基线：按项目 Boot 版本；历史参考需迁移
 * 体系路线：容器/配置 → Web/持久化 → 事务/缓存 → 安全/消息/微服务
 *
 * ## 参数、返回值与边界
 *
 * ### 参数与含义
 * noticeService(@Qualifier("email") Notifier notifier)：指定email Bean；NoticeService.notify(String text)：消息。
 *
 * ### 返回值
 * NoticeService实例；notify返回Notifier.send的String结果，默认email:加原文本。
 *
 * ### 边界与错误处理
 * text=null/空白抛IllegalArgumentException；注入器失败/发送异常不吞；直接构造null notifier无专门保护。两个Notifier实现不实际发信，不能自行假定短信被选中。
 *
 * 未明确规定的额外输入类型、长度或业务上限，不作为本题隐含要求；以给定签名及源码中的校验为准。
 *
 */
package project_coach_practice.exercise_ebfaa1727c02437f8830a469f1bf4b2a;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringIocExercise {
    @Bean("email")
    Notifier email() {
        return text -> "email:" + text;
    }

    @Bean("sms")
    Notifier sms() {
        return text -> "sms:" + text;
    }

    @Bean
    NoticeService noticeService(@Qualifier("email") Notifier notifier) {
        return new NoticeService(notifier);
    }

    public interface Notifier {
        String send(String text);
    }

    public static final class NoticeService {
        private final Notifier notifier;

        public NoticeService(Notifier notifier) {
            this.notifier = notifier;
        }

        public String notify(String text) {
            if (text == null || text.isBlank()) throw new IllegalArgumentException("text不能为空");
            return notifier.send(text);
        }
    }
}
