/*
 * 练习契约（与下方代码框架配套）
 * # 多环境通知配置
 *
 * 技术：Spring | 难度：基础
 *
 *
 * 参考：SpringAll / 02.Spring-Boot-Config
 * https://github.com/wuyouzhuguli/SpringAll/tree/614d2578d9495acf53cc02f2dee9c6131cc5e51a/02.Spring-Boot-Config
 * 题目为根据参考主题原创的练习，不是仓库原测试或答案。参考快照含 Boot 1.x/2.x 历史示例；按你的项目版本选择 API、依赖和安全配置。不要照搬旧依赖、口令、HTTP 仓库或已废弃的安全配置。
 *
 * ## 验收清单
 * - [ ] 切换 Profile 得到不同配置
 * - [ ] 缺少必填配置时明确失败
 * - [ ] 测试覆盖配置覆盖优先级且不输出密钥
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
 * Spring → 启动与配置 → 外部化配置与 Profile
 * 题目 ID：springall-config
 *
 * 环境基线：按项目 Boot 版本；历史参考需迁移
 * 体系路线：容器/配置 → Web/持久化 → 事务/缓存 → 安全/消息/微服务
 *
 * ## 参数、返回值与边界
 *
 * ### 参数与含义
 * Notice(URI endpoint,int timeoutMs,boolean enabled)：notice.endpoint、timeout-ms、enabled配置；noticeClient(Notice config)。
 *
 * ### 返回值
 * NoticeClient(URI endpoint,int timeoutMs,boolean enabled)。
 *
 * ### 边界与错误处理
 * 配置绑定校验endpoint非null、timeoutMs为1..30000；Bean创建要求HTTPS（忽略scheme大小写），否则IllegalArgumentException/启动失败。没有源码默认超时，不应杜撰；布尔缺省遵循绑定的false。
 *
 * 未明确规定的额外输入类型、长度或业务上限，不作为本题隐含要求；以给定签名及源码中的校验为准。
 * ## 场景与任务
 * 通过类型安全配置绑定通知地址、超时和开关，为 dev/test 提供不同配置；敏感参数从环境注入，启动时验证非法值。
 *
 */
package project_coach_practice.exercise_c5e13a44de164f32acd115c77d1e22f5;

import java.net.URI;

import jakarta.validation.constraints.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.boot.context.properties.*;
import org.springframework.context.annotation.*;

@Configuration
@EnableConfigurationProperties(SpringallConfigExercise.Notice.class)
public class SpringallConfigExercise {
    @Bean
    NoticeClient noticeClient(Notice config) {
        return new NoticeClient(config.endpoint,config.timeoutMs,config.enabled);
    }

    @Validated
    @ConfigurationProperties(prefix = "notice")
    public record Notice(@NotNull URI endpoint, @Min(1) @Max(30000) int timeoutMs, boolean enabled) {
    }

    public record NoticeClient(URI endpoint, int timeoutMs, boolean enabled) {
    }
}
