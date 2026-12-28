/*
 * 练习契约（与下方代码框架配套）
 * # 用户查询与 SQL 注入边界
 *
 * 技术：Spring | 难度：基础
 *
 * ## 场景与任务
 * 实现根据用户名查询与新增用户的 Mapper，使用参数绑定，记录影响行数；测试数据库约束和恶意输入。
 *
 * 参考：SpringAll / 03.Spring-Boot-MyBatis
 * https://github.com/wuyouzhuguli/SpringAll/tree/614d2578d9495acf53cc02f2dee9c6131cc5e51a/03.Spring-Boot-MyBatis
 * 题目为根据参考主题原创的练习，不是仓库原测试或答案。参考快照含 Boot 1.x/2.x 历史示例；按你的项目版本选择 API、依赖和安全配置。不要照搬旧依赖、口令、HTTP 仓库或已废弃的安全配置。
 *
 * ## 验收清单
 * - [ ] 正常记录可写入再查询
 * - [ ] 恶意用户名不能改变查询语义
 * - [ ] 重复业务键得到明确错误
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
 * Spring → 持久化与分页 → MyBatis 参数绑定
 * 题目 ID：springall-mybatis
 *
 * 环境基线：按项目 Boot 版本；历史参考需迁移
 * 体系路线：容器/配置 → Web/持久化 → 事务/缓存 → 安全/消息/微服务
 *
 * ## 参数、返回值与边界
 *
 * ### 参数与含义
 * Users.find(@Param("name") String name)；insert(String name)；create(String name)：用户名称。
 *
 * ### 返回值
 * find为Optional<User(Long id,String name)>，insert为受影响行数int，create返回插入后查得User。
 *
 * ### 边界与错误处理
 * create拒绝null/空白IllegalArgumentException；插入行数!=1抛IllegalStateException，回查缺失orElseThrow；SQL参数绑定。重复键由数据库唯一约束报错；源码未实现Controller层409映射，不把建议当已实现。
 *
 * 未明确规定的额外输入类型、长度或业务上限，不作为本题隐含要求；以给定签名及源码中的校验为准。
 *
 */
package project_coach_practice.exercise_45fc29e0ac8a478cb1e40886dddb39b3;

import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Validated
@Service
public class SpringallMybatisExercise {
    private final Users users;

    public SpringallMybatisExercise(Users users) {
        this.users = users;
    }

    public User create(@NotNull String name) {
        int i= users.insert(name);
        if(i!=1){
           throw new IllegalStateException();
        }
       return users.find(name).orElseThrow(()->new IllegalStateException("未查到"+name));
    }

    @Mapper
    public interface Users {
        @Select("SELECT id,name FROM practice_users WHERE name=#{name}")
        Optional<User> find(@Param("name")  String name);

        @Insert("INSERT INTO practice_users(name) VALUES(#{name})")
        int insert(@Param("name")String name);
    }

    public record User(@NotNull Long id,@NotNull String name) {
    }
}
