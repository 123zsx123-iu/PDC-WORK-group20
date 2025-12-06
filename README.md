# Who Wants to Be a Millionaire? 🎮💰

一个完整的Java桌面游戏实现,基于经典的电视节目"谁想成为百万富翁"。

## 📋 项目概述

这是一个使用Java 21开发的GUI桌面应用程序,实现了完整的"谁想成为百万富翁"游戏玩法,包括:
- 15道递进难度的问题
- 三种救生索(50:50、电话求助、现场观众投票)
- 奖金阶梯系统
- 安全港机制
- 高分榜系统
- Apache Derby数据库存储

## 🎯 项目要求完成情况

### ✅ 技术要求
- ✅ 使用GUI(Swing)开发,禁止CUI
- ✅ 基于Java 21开发
- ✅ 使用Apache Derby数据库
- ✅ Maven项目管理
- ✅ 面向对象设计(封装、继承、多态、抽象)
- ✅ 遵循SOLID设计原则
- ✅ JUnit 5单元测试
- ✅ 健壮的错误处理
- ✅ 自动数据库部署

### 🏗️ 架构设计

项目采用经典的分层架构:

```
com.millionaire
├── Main.java              # 应用程序入口
├── model/                 # 数据模型层
│   ├── Question.java      # 问题实体
│   └── Player.java        # 玩家实体
├── dao/                   # 数据访问层
│   ├── QuestionDAO.java   # 问题数据访问
│   └── PlayerDAO.java     # 玩家数据访问
├── database/              # 数据库管理
│   └── DatabaseManager.java  # 单例模式数据库管理器
├── service/               # 业务逻辑层
│   └── GameService.java   # 游戏核心逻辑
└── ui/                    # 用户界面层
    ├── MainMenuFrame.java # 主菜单界面
    └── GameFrame.java     # 游戏界面
```

### 🎨 OOP设计原则体现

1. **封装 (Encapsulation)**
   - 所有模型类使用私有字段和公共getter/setter
   - DatabaseManager隐藏数据库连接细节

2. **抽象 (Abstraction)**
   - DAO层抽象数据库操作
   - Service层抽象业务逻辑

3. **单一职责原则 (Single Responsibility)**
   - 每个类只负责一个功能模块
   - DAO只负责数据访问,Service只负责业务逻辑

4. **开闭原则 (Open/Closed)**
   - 系统易于扩展新功能(如添加新的救生索类型)
   - 无需修改现有代码

5. **依赖注入 (Dependency Injection)**
   - Service层依赖DAO接口,便于测试和维护

## 🚀 快速开始

### 前置要求

- JDK 21
- Maven 3.6+

### 构建项目

```bash
cd "/Users/apple/Desktop/Who Wants to Be a Millionaire?"
mvn clean package
```

### 运行游戏

```bash
java -cp "target/who-wants-to-be-millionaire-1.0.0.jar:target/lib/*" com.millionaire.Main
```

或者使用Maven运行:

```bash
mvn exec:java -Dexec.mainClass="com.millionaire.Main"
```

### 运行测试

```bash
mvn test
```

## 🎮 游戏玩法

### 基本规则

1. **15道问题**: 游戏包含15道递进难度的问题
2. **奖金阶梯**: 
   - 问题1-5: $100 - $1,000 (简单)
   - 问题6-10: $2,000 - $32,000 (中等)
   - 问题11-15: $64,000 - $1,000,000 (困难)
3. **安全港**: 第5题($1,000)和第10题($32,000)是安全港
4. **答错后果**: 答错会掉到最近的安全港奖金

### 救生索 (Lifelines)

每种救生索只能使用一次:

1. **50:50** 🎯
   - 移除两个错误答案
   - 留下一个正确答案和一个错误答案

2. **电话求助** 📞
   - 向"朋友"寻求建议
   - 显示建议答案和置信度
   - 75%概率正确

3. **现场观众** 👥
   - 观众投票
   - 显示四个选项的百分比分布
   - 通常会偏向正确答案

### 游戏选项

- **继续**: 回答当前问题,继续游戏
- **带走奖金**: 放弃当前问题,带走已获得的奖金

## 📊 数据库设计

### Questions表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键(自增) |
| question_text | VARCHAR(500) | 问题文本 |
| option_a | VARCHAR(200) | 选项A |
| option_b | VARCHAR(200) | 选项B |
| option_c | VARCHAR(200) | 选项C |
| option_d | VARCHAR(200) | 选项D |
| correct_answer | CHAR(1) | 正确答案(A/B/C/D) |
| difficulty | INTEGER | 难度(1-15) |
| category | VARCHAR(50) | 分类 |

### Players表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键(自增) |
| name | VARCHAR(100) | 玩家姓名 |
| score | INTEGER | 得分 |
| date_played | TIMESTAMP | 游戏时间 |
| questions_answered | INTEGER | 回答问题数 |

## 🧪 测试覆盖

项目包含完整的JUnit 5单元测试:

- `QuestionTest`: 测试Question模型的所有功能
- `PlayerTest`: 测试Player模型的所有功能
- `GameServiceTest`: 测试游戏核心逻辑,包括:
  - 游戏流程
  - 答题逻辑
  - 救生索功能
  - 奖金计算
  - 游戏状态管理

## 🎨 用户界面

### 主菜单
- 开始新游戏
- 查看高分榜
- 退出游戏

### 游戏界面
- 问题显示区
- 四个答案选项
- 奖金阶梯显示
- 救生索按钮
- 带走奖金按钮

## 📦 依赖项

- **Apache Derby 10.17.1.0**: 嵌入式数据库
- **JUnit 5.10.1**: 单元测试框架
- **Java Swing**: GUI框架(JDK内置)

## 🔧 开发工具

- **IDE**: NetBeans 23 / IntelliJ IDEA / VS Code
- **构建工具**: Maven
- **JDK**: Java 21

## 🐛 错误处理

项目实现了健壮的错误处理:
- 数据库连接失败处理
- SQL异常捕获和记录
- 用户输入验证
- 资源自动清理(Shutdown Hook)
- 完整的日志记录

## 📝 特性亮点

1. **自动数据库初始化**: 首次运行自动创建表和插入示例问题
2. **智能问题选择**: 根据难度递进自动选择不相重复的问题
3. **精美UI设计**: 渐变背景、按钮悬停效果、专业配色
4. **完整游戏状态**: 保存游戏记录,支持高分榜
5. **安全退出**: 自动关闭数据库连接,防止数据损坏

## 🎓 学习要点

本项目展示了以下Java高级特性:
- Lambda表达式和Stream API
- Try-with-resources自动资源管理
- Text Blocks (Java 13+)
- Switch表达式
- Singleton设计模式
- DAO设计模式
- MVC架构模式

## 📄 许可证

本项目为教育目的创建,遵循学术诚信原则。

## 👨‍💻 作者

创建于2024年12月,使用Java 21和Apache Derby开发。

---

**祝你好运,成为百万富翁! 🎉💰**
