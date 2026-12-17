package com.example.app.l05validation;

import jakarta.validation.constraints.*;

/**
 * 【第 5 课】参数校验：接收前端 JSON 用的"请求对象"
 *
 * 注解就是第 4 课学的自定义注解套路——Spring 用校验框架反射读这些标签，
 * 不合法自动报错，不用你手写 if。
 *
 * ============ 三兄弟：@NotNull / @NotBlank / @NotEmpty 区别 ============
 * 对 String "" （空串）和 "  "（空格串）的判定是核心差异：
 *
 *   值 =          | null  | ""    | "  "  | "abc" |
 *   @NotNull     |  ✗    |  ✓    |  ✓    |  ✓    |   只管"是不是 null"
 *   @NotBlank    |  ✗    |  ✗    |  ✗    |  ✓    |   字符串专用：trim 后必须有内容
 *   @NotEmpty    |  ✗    |  ✗    |  ✓    |  ✓    |   长度>0 即可（空格也算长度）
 *
 *   用法选择：
 *   - String 且必须有实际内容（用户名、标题）→ @NotBlank（最常用）
 *   - 集合/数组/Map 非空（List 里至少一项）→ @NotEmpty（不能用于 String 语义歧义场景外，
 *     技术上也能贴 String，但团队里一般留给了集合）
 *   - 数字/日期/对象等"null 就是错"，但 0、false、"" 可能合法 → @NotNull
 *
 * ============ 其他常用 ============
 * @Size(min,max)   String 长度 / 集合大小范围
 * @Min/@Max        数值范围（只用于数字）
 * @Email           简单格式检查（有 @、前后非空；不做真实存在性验证）
 * @Pattern(regexp) 正则匹配（手机号等）
 * @Valid           不是约束，是"开关"：贴在 Controller 参数上才触发校验本对象
 *                  嵌套对象字段要级联校验，也得在嵌套属性上贴 @Valid
 */
public class UserCreateReq {

    // @NotBlank：String 必填且 trim 后不能为空串（null、""、"  " 全部拒绝）
    @NotBlank(message = "名字不能为空")
    // @Size：叠加限制长度，两个注解同时生效，都过才算合法
    @Size(min = 2, max = 20, message = "名字长度 2-20")
    private String name;

    // 注意用 Integer 不用 int：JSON 没传这个字段时是 null，
    // int 接 null 会在 JSON 转换层直接炸，Integer + @NotNull 才能给出友好错误
    @NotNull(message = "年龄必填")
    // @Min/@Max：数值范围（0 是合法的，所以 @NotNull 拦不住 0，要范围就得单独限）
    @Min(value = 0, message = "年龄不能为负")
    @Max(value = 150, message = "年龄太大了")
    private Integer age;

    // @Email：字段可以为 null（不填合法），但填了就必须格式正确——
    // "有值才校验"是绝大多数注解的默认行为（null 一律放行，只有 NotNull 系拦截 null）
    @Email(message = "邮箱格式不对")
    private String email;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
