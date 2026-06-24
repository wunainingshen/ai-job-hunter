-- ============================================
-- AI-Powered Job Hunter 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS job_hunter DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE job_hunter;

-- 确保连接使用utf8mb4编码
SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;

-- 禁用外键检查，避免删除顺序问题
SET FOREIGN_KEY_CHECKS = 0;

-- -------------------------------------------
-- 用户表
-- -------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `education` VARCHAR(50) DEFAULT NULL COMMENT '学历',
    `school` VARCHAR(100) DEFAULT NULL COMMENT '学校',
    `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
    `skills_json` JSON DEFAULT NULL COMMENT '技能栈JSON',
    `avatar_url` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -------------------------------------------
-- 岗位JD表
-- -------------------------------------------
DROP TABLE IF EXISTS `job_description`;
CREATE TABLE `job_description` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'JD ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `company` VARCHAR(100) DEFAULT NULL COMMENT '公司名称',
    `position` VARCHAR(100) DEFAULT NULL COMMENT '岗位名称',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '工作地点',
    `raw_text` TEXT NOT NULL COMMENT 'JD原始文本',
    `extracted_skills_json` JSON DEFAULT NULL COMMENT '提取的技能要求JSON',
    `match_score` DECIMAL(5,2) DEFAULT NULL COMMENT '匹配度评分',
    `gap_analysis_json` JSON DEFAULT NULL COMMENT '差距分析JSON',
    `ai_analysis` TEXT DEFAULT NULL COMMENT 'AI分析结果',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_jd_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位JD表';

-- -------------------------------------------
-- 学习计划表
-- -------------------------------------------
DROP TABLE IF EXISTS `study_plan`;
CREATE TABLE `study_plan` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `jd_id` BIGINT DEFAULT NULL COMMENT '关联JD ID',
    `title` VARCHAR(200) NOT NULL COMMENT '计划标题',
    `plan_json` JSON NOT NULL COMMENT '计划内容JSON',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/in_progress/completed',
    `estimated_hours` INT DEFAULT 0 COMMENT '预计学时',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_plan_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

-- -------------------------------------------
-- 八股文题库表
-- -------------------------------------------
DROP TABLE IF EXISTS `question_bank`;
CREATE TABLE `question_bank` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '题目ID',
    `category` VARCHAR(50) NOT NULL COMMENT '技术分类',
    `sub_category` VARCHAR(50) DEFAULT NULL COMMENT '子分类',
    `question` TEXT NOT NULL COMMENT '问题',
    `answer` TEXT NOT NULL COMMENT '标准答案',
    `key_points` JSON DEFAULT NULL COMMENT '考察点JSON',
    `follow_ups` JSON DEFAULT NULL COMMENT '常见追问JSON',
    `difficulty` INT DEFAULT 1 COMMENT '难度: 1-简单 2-中等 3-困难',
    `tags` JSON DEFAULT NULL COMMENT '标签JSON',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_difficulty` (`difficulty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='八股文题库表';

-- -------------------------------------------
-- 用户做题记录表
-- -------------------------------------------
DROP TABLE IF EXISTS `user_question_record`;
CREATE TABLE `user_question_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `question_id` BIGINT NOT NULL COMMENT '题目ID',
    `is_correct` TINYINT(1) DEFAULT NULL COMMENT '是否正确',
    `answer_text` TEXT DEFAULT NULL COMMENT '用户答案',
    `is_collected` TINYINT(1) DEFAULT 0 COMMENT '是否收藏',
    `review_count` INT DEFAULT 0 COMMENT '复习次数',
    `next_review_at` DATETIME DEFAULT NULL COMMENT '下次复习时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_record_question` FOREIGN KEY (`question_id`) REFERENCES `question_bank` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户做题记录表';

-- -------------------------------------------
-- 用户学习进度表
-- -------------------------------------------
DROP TABLE IF EXISTS `user_progress`;
CREATE TABLE `user_progress` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '进度ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `category` VARCHAR(50) NOT NULL COMMENT '技术分类',
    `mastered_count` INT DEFAULT 0 COMMENT '已掌握数量',
    `total_count` INT DEFAULT 0 COMMENT '总题目数量',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_category` (`user_id`, `category`),
    CONSTRAINT `fk_progress_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户学习进度表';

-- -------------------------------------------
-- 模拟面试记录表
-- -------------------------------------------
DROP TABLE IF EXISTS `interview_session`;
CREATE TABLE `interview_session` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '面试ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `jd_id` BIGINT DEFAULT NULL COMMENT '关联JD ID',
    `questions_json` JSON DEFAULT NULL COMMENT '面试问题JSON',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '面试评分',
    `feedback` TEXT DEFAULT NULL COMMENT '反馈建议',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_interview_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模拟面试记录表';

-- -------------------------------------------
-- 插入八股文初始数据
-- -------------------------------------------
INSERT INTO `question_bank` (`category`, `sub_category`, `question`, `answer`, `key_points`, `follow_ups`, `difficulty`, `tags`) VALUES
-- Java基础
('Java', '面向对象', '面向对象三大特性是什么？请分别解释', '封装、继承、多态。\n\n1. 封装：将数据和操作数据的方法绑定，对外只暴露必要接口，隐藏内部实现。降低耦合、提高安全性。\n2. 继承：子类继承父类的属性和方法，实现代码复用。Java只支持单继承，但可实现多个接口。\n3. 多态：同一方法在不同对象上有不同表现。编译时多态(重载)和运行时多态(重写+向上转型)。', '["封装","继承","多态","接口","抽象类"]', '["抽象类和接口的区别？","多态的实现原理？","Java为什么不支持多继承？"]', 1, '["Java基础","面向对象"]'),

('Java', '面向对象', '抽象类和接口的区别？', '1. 抽象类可以有构造方法、成员变量、非抽象方法；接口只能有常量和抽象方法(Java8后可有default方法)\n2. 类只能单继承但可多实现接口\n3. 抽象类体现is-a关系，接口体现has-a能力\n4. 抽象类成员可以有各种访问修饰符，接口默认public', '["抽象类","接口","default方法","单继承多实现"]', '["什么时候用抽象类，什么时候用接口？","Java 8接口新特性？","函数式接口是什么？"]', 1, '["Java基础","面向对象"]'),

('Java', '集合框架', 'HashMap的底层原理是什么？', '数组+链表+红黑树(Java8+)。\n\n1. 默认容量16，负载因子0.75\n2. put流程：计算hash → 定位桶 → 空桶直接放 → 非空比较key → 相同覆盖 → 不同链表尾插 → 链表长度≥8且数组≥64转红黑树\n3. 扩容：容量翻倍，重新rehash\n4. Java8利用高低位拆分优化扩容', '["数组","链表","红黑树","hash","扩容","负载因子"]', '["HashMap线程安全问题？","ConcurrentHashMap原理？","为什么容量是2的幂？","hash冲突解决方案？"]', 2, '["Java集合","HashMap"]'),

('Java', '集合框架', 'ConcurrentHashMap的实现原理？', 'Java7：分段锁(Segment)，每个Segment是一个ReentrantLock。\n\nJava8：CAS+synchronized，锁粒度更细，只锁单个桶(数组节点)。\n\n1. put：CAS写空桶，synchronized锁非空桶\n2. 读：无锁，利用volatile保证可见性\n3. size：CAS统计，类似LongAdder思路', '["分段锁","CAS","synchronized","volatile","并发"]', '["HashMap和Hashtable的区别？","为什么不用Collections.synchronizedMap？","JDK8为什么放弃分段锁？"]', 2, '["Java集合","并发"]'),

('Java', '多线程', '创建线程有哪几种方式？', '1. 继承Thread类\n2. 实现Runnable接口\n3. 实现Callable接口（有返回值，配合FutureTask）\n4. 线程池（推荐，通过ExecutorService）\n\n推荐使用线程池，避免频繁创建销毁线程的开销。', '["Thread","Runnable","Callable","线程池","ExecutorService"]', '["线程池核心参数有哪些？","execute和submit的区别？","线程池的拒绝策略？"]', 1, '["Java并发","线程"]'),

('Java', '多线程', 'synchronized关键字的原理？', '基于对象监视器(Monitor)实现。\n\n1. 修饰实例方法：锁当前对象实例\n2. 修饰静态方法：锁当前类的Class对象\n3. 修饰代码块：锁指定对象\n\n底层：字节码monitorenter/monitorexit指令，对象头Mark Word存储锁信息。\n\n锁升级：无锁 → 偏向锁 → 轻量级锁(CAS自旋) → 重量级锁(阻塞)', '["Monitor","Mark Word","锁升级","偏向锁","轻量级锁"]', '["synchronized和ReentrantLock的区别？","锁升级过程详细说说？","什么是可重入锁？"]', 2, '["Java并发","锁"]'),

('Java', 'JVM', 'JVM内存模型包括哪些区域？', '运行时数据区：\n\n1. 程序计数器：当前线程执行的字节码行号，线程私有\n2. 虚拟机栈：存储栈帧(局部变量表、操作数栈、动态链接、返回地址)，线程私有\n3. 本地方法栈：Native方法，线程私有\n4. 堆：对象实例分配，GC主要工作区，线程共享。分新生代(Eden+S0+S1)和老年代\n5. 方法区/元空间(Java8+)：类信息、常量、静态变量，使用本地内存', '["堆","栈","方法区","元空间","GC"]', '["堆和栈的区别？","什么情况会OOM？","元空间和永久代的区别？"]', 2, '["JVM","内存模型"]'),

('Java', 'JVM', '垃圾回收算法有哪些？', '1. 标记-清除：标记可回收对象后清除，会产生内存碎片\n2. 标记-整理：标记后将存活对象移到一端，无碎片但移动成本高\n3. 复制算法：将内存分两块，只使用一块，GC时复制存活对象到另一块。新生代用(Eden:S0:S1 = 8:1:1)\n4. 分代收集：新生代用复制算法，老年代用标记-清除或标记-整理', '["标记-清除","标记-整理","复制算法","分代收集","新生代","老年代"]', '["GC Roots有哪些？","常见垃圾收集器？","G1收集器特点？"]', 2, '["JVM","GC"]'),

-- MySQL
('MySQL', '索引', 'MySQL索引的底层数据结构是什么？为什么用B+树？', 'B+树。\n\n为什么不用其他结构：\n1. 哈希：不支持范围查询\n2. 二叉树/红黑树：树高大，磁盘IO多\n3. B树：非叶子节点也存数据，同样空间能存的key更少\n\nB+树优势：\n1. 非叶子节点只存key，树更矮，IO更少\n2. 叶子节点链表连接，范围查询高效\n3. 所有数据在叶子节点，查询稳定O(logN)', '["B+树","索引","磁盘IO","范围查询"]', '["聚簇索引和非聚簇索引区别？","什么是回表？","覆盖索引是什么？","最左前缀原则？"]', 2, '["MySQL","索引"]'),

('MySQL', '事务', 'MySQL事务的ACID特性是什么？', 'A(原子性)：事务是不可分割的工作单位，要么全做要么全做。undo log实现。\n\nC(一致性)：事务前后数据库从一个一致状态到另一个一致状态。是目的，AID是手段。\n\nI(隔离性)：并发事务之间互不干扰。锁和MVCC实现。\n\nD(持久性)：事务提交后对数据库的改变是永久的。redo log实现。', '["原子性","一致性","隔离性","持久性","undo log","redo log"]', '["四种隔离级别？","MVCC原理？","什么是幻读？"]', 2, '["MySQL","事务"]'),

('MySQL', '事务', 'MySQL的四种事务隔离级别分别是什么？', '1. 读未提交(Read Uncommitted)：可能脏读、不可重复读、幻读\n2. 读已提交(Read Committed)：解决脏读。Oracle默认\n3. 可重复读(Repeatable Read)：解决脏读、不可重复读。MySQL默认。InnoDB通过MVCC+间隙锁部分解决幻读\n4. 串行化(Serializable)：解决所有问题，但并发性能最差', '["脏读","不可重复读","幻读","MVCC","间隙锁"]', '["MVCC如何实现？","当前读和快照读区别？","InnoDB如何解决幻读？"]', 2, '["MySQL","事务"]'),

('MySQL', 'SQL优化', '如何进行SQL优化？', '1. 使用EXPLAIN分析执行计划，关注type、key、rows、Extra\n2. 避免全表扫描，合理建立索引\n3. 避免索引失效：函数操作、隐式转换、OR条件、!=/<>/NOT IN、前导模糊查询\n4. 小表驱动大表，用EXISTS替代IN\n5. 只查需要的列，避免SELECT *\n6. 合理使用覆盖索引，减少回表\n7. 分页优化：延迟关联', '["EXPLAIN","索引失效","覆盖索引","分页优化"]', '["EXPLAIN各字段含义？","什么情况索引会失效？","慢SQL如何排查？"]', 2, '["MySQL","SQL优化"]'),

-- Redis
('Redis', '数据结构', 'Redis有哪些数据结构？各自的应用场景？', '1. String：缓存、计数器、分布式锁、Session\n2. Hash：对象存储(用户信息、商品信息)\n3. List：消息队列、最新列表、时间线\n4. Set：去重、共同关注、抽奖\n5. ZSet(Sorted Set)：排行榜、延迟队列、滑动窗口\n\n高级数据结构：\n6. Bitmap：签到统计、布隆过滤器\n7. HyperLogLog：UV统计\n8. Geo：地理位置', '["String","Hash","List","Set","ZSet","Bitmap"]', '["ZSet底层实现？","Redis为什么这么快？","单线程为什么效率高？"]', 1, '["Redis","数据结构"]'),

('Redis', '缓存', '什么是缓存穿透、缓存击穿、缓存雪崩？如何解决？', '缓存穿透：查询不存在的数据，缓存和DB都查不到。解决：布隆过滤器、缓存空值。\n\n缓存击穿：热点key过期，大量请求打到DB。解决：互斥锁、永不过期+异步更新。\n\n缓存雪崩：大量key同时过期或Redis宕机。解决：随机TTL、集群部署、限流降级。', '["穿透","击穿","雪崩","布隆过滤器","互斥锁"]', '["布隆过滤器原理？","Redis持久化方式？","Redis集群方案？"]', 2, '["Redis","缓存"]'),

('Redis', '分布式锁', 'Redis如何实现分布式锁？', '1. 加锁：SET key value NX EX timeout（原子操作）\n2. 释放锁：Lua脚本保证原子性（先判断value再删除）\n3. 锁续期：看门狗机制（Redisson自动续期）\n\n注意事项：\n- value用唯一标识(如UUID)，防止误删\n- 设置过期时间，防止死锁\n- 释放锁要原子性\n- 可重入：Redisson用Hash记录重入次数', '["SETNX","Lua脚本","Redisson","看门狗","可重入"]', '["Redisson原理？","RedLock算法？","分布式锁和本地锁的区别？"]', 2, '["Redis","分布式锁"]'),

-- Spring
('Spring', 'IoC', '什么是Spring IoC和DI？', 'IoC(控制反转)：将对象创建和依赖关系管理交给Spring容器，而不是程序员手动new。降低了代码耦合度。\n\nDI(依赖注入)：IoC的具体实现方式。Spring通过构造器注入、setter注入或字段注入(@Autowired)将依赖对象注入到需要的地方。\n\n好处：解耦、便于测试、便于管理对象生命周期。', '["IoC","DI","容器","解耦","@Autowired"]', '["@Autowired和@Resource区别？","Bean的生命周期？","Bean的作用域？"]', 1, '["Spring","IoC"]'),

('Spring', 'AOP', '什么是Spring AOP？有哪些应用场景？', 'AOP(面向切面编程)：在不修改源代码的情况下，对方法进行增强。\n\n核心概念：\n1. 切面(Aspect)：横切关注点的模块化\n2. 连接点(JoinPoint)：程序执行的某个位置\n3. 切入点(Pointcut)：匹配连接点的表达式\n4. 通知(Advice)：前置、后置、环绕、异常、最终\n\n应用场景：日志记录、权限校验、事务管理、性能监控、缓存处理\n\n实现：JDK动态代理(接口)或CGLIB(类)', '["切面","连接点","切入点","通知","动态代理"]', '["JDK动态代理和CGLIB区别？","AOP失效的场景？","@Transactional失效原因？"]', 2, '["Spring","AOP"]'),

('SpringBoot', '自动配置', 'Spring Boot自动配置原理是什么？', '1. @SpringBootApplication包含@EnableAutoConfiguration\n2. @EnableAutoConfiguration通过@Import加载AutoConfigurationImportSelector\n3. AutoConfigurationImportSelector读取META-INF/spring.factories中的自动配置类\n4. 每个配置类通过@Conditional系列注解判断是否生效\n5. 配置类通过@Bean注册组件，通过@ConfigurationProperties绑定配置\n\n核心：约定优于配置 + 条件装配', '["@EnableAutoConfiguration","spring.factories","@Conditional","约定优于配置"]', '["如何自定义Starter？","@Conditional系列注解？","配置加载顺序？"]', 2, '["SpringBoot","自动配置"]'),

-- 计算机网络
('网络', 'HTTP', 'HTTP和HTTPS的区别？', '1. HTTP明文传输不安全；HTTPS = HTTP + SSL/TLS加密\n2. HTTP端口80；HTTPS端口443\n3. HTTPS需要CA证书\n4. HTTPS握手过程：\n   a. 客户端发起请求，发送支持的加密算法\n   b. 服务器返回CA证书和公钥\n   c. 客户端验证证书，生成随机密钥，用公钥加密发送\n   d. 服务器用私钥解密，双方使用对称密钥通信\n\n非对称加密交换密钥，对称加密传输数据', '["SSL/TLS","对称加密","非对称加密","CA证书","数字签名"]', '["TCP三次握手？","HTTP状态码？","HTTP长连接？"]', 2, '["网络","HTTP"]'),

('网络', 'TCP', 'TCP三次握手和四次挥手的过程？', '三次握手：\n1. 客户端→SYN→服务器 (SYN_SENT)\n2. 服务器→SYN+ACK→客户端 (SYN_RCVD)\n3. 客户端→ACK→服务器 (ESTABLISHED)\n\n四次挥手：\n1. 客户端→FIN→服务器 (FIN_WAIT_1)\n2. 服务器→ACK→客户端 (CLOSE_WAIT)\n3. 服务器→FIN→客户端 (LAST_ACK)\n4. 客户端→ACK→服务器 (TIME_WAIT → 2MSL后CLOSED)\n\n为什么三次：防止已失效的连接请求到达服务器\n为什么四次：全双工，每个方向需单独关闭', '["SYN","ACK","FIN","TIME_WAIT","全双工"]', '["为什么不是两次握手？","TIME_WAIT的作用？","SYN Flood攻击？"]', 2, '["网络","TCP"]'),

-- 操作系统
('操作系统', '进程线程', '进程和线程的区别？', '1. 进程是资源分配的基本单位；线程是CPU调度的基本单位\n2. 一个进程可以包含多个线程；线程共享进程的资源\n3. 进程间通信(IPC)需要特殊机制：管道、消息队列、共享内存、信号量、Socket\n4. 线程间通信可以直接读写共享变量（需要同步机制）\n5. 进程创建销毁开销大；线程轻量级\n6. 进程间相互隔离，一个崩溃不影响其他；线程一个崩溃整个进程退出', '["进程","线程","IPC","资源共享","调度"]', '["线程同步方式？","什么是协程？","用户态和内核态？"]', 1, '["操作系统","进程线程"]'),

('操作系统', '死锁', '什么是死锁？如何预防？', '死锁：两个或多个线程互相等待对方持有的资源，导致都无法继续执行。\n\n死锁四个必要条件：\n1. 互斥：资源不能同时被多个线程使用\n2. 持有并等待：持有资源的同时等待其他资源\n3. 不可剥夺：已获得的资源不能被强制剥夺\n4. 循环等待：存在等待环路\n\n预防：破坏任一条件\n- 一次性申请所有资源\n- 申请不到释放已有资源\n- 资源按序申请\n- 超时放弃', '["互斥","持有并等待","不可剥夺","循环等待","预防"]', '["如何检测死锁？","死锁和活锁的区别？","饥饿是什么？"]', 2, '["操作系统","死锁"]'),

-- 项目相关
('项目', '场景题', '如何设计一个秒杀系统？', '1. 前端：页面静态化、CDN加速、按钮防重、验证码\n2. 接入层：Nginx限流、负载均衡\n3. 服务层：\n   - Redis预减库存(DECR原子操作)\n   - 内存标记减少Redis访问\n   - 请求队列异步处理\n   - 令牌桶/漏桶限流\n4. 数据层：\n   - 库存扣减用乐观锁(version)\n   - 订单异步创建(消息队列)\n   - 数据库乐观锁防超卖\n5. 兜底：熔断降级、库存回补', '["限流","缓存","异步","乐观锁","降级"]', '["如何保证不超卖？","如何防止重复下单？","如何处理订单超时未支付？"]', 3, '["项目","系统设计"]'),

('项目', '场景题', 'Redis缓存和数据库双写一致性如何保证？', '1. 读：先读缓存，缓存没有读DB，写入缓存\n2. 写：先更新DB，再删除缓存（Cache Aside Pattern）\n\n为什么删缓存而不是更新：\n- 避免并发写导致缓存脏数据\n- 懒加载思想，下次读时再加载\n\n延迟双删：写DB → 删缓存 → sleep → 再删缓存\n\n强一致方案：\n- 延迟双删\n- 订阅binlog异步更新缓存\n- 分布式事务（性能差）\n\n最终一致：设置合理TTL兜底', '["Cache Aside","延迟双删","binlog","最终一致"]', '["为什么先更新DB再删缓存？","删除缓存失败怎么办？","什么场景用读写穿透？"]', 2, '["项目","缓存"]');

-- -------------------------------------------
-- 创建默认用户 (密码: 123456, BCrypt加密)
-- -------------------------------------------
INSERT INTO `user` (`username`, `password_hash`, `email`, `education`, `school`, `major`, `skills_json`) VALUES
('demo', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'demo@example.com', '本科', '示例大学', '计算机科学与技术', '["Java","MySQL","Redis","Spring Boot"]');

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;
