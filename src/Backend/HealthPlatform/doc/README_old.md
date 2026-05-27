# 后端服务
## 一、基础服务配置
## **1.mysql**
### 1.1简介
mysql中现在共有7张表 `h_user` `h_user_mail` `h_user_phone` `h_file` `h_task` `h_task_file` `h_model`

#### 1.1.1用户域
其中关于用户信息存储的表为 `h_user` `h_user_mail` `h_user_phone`

- `h_user` 用户主表
- `h_user_mail` 用户邮箱表
- `h_user_phone` 用户电话表

基础阶段完成后将合并这三张表 无效信息冗余

#### 1.1.2文件与任务域
其中关于任务信息存储的表为 `h_file` `h_task` `h_task_file`

- `h_file` 文件表
- `h_task` 任务表
- `h_task_file` 任务文件对应表

基础阶段完成后将优化这三张表 减少信息冗余

#### 1.1.3模型域
其中关于模型信息存储的表为 `h_model`

- `h_model` 模型表

该表暂时无用


### 1.2配置
- 用户名 `root`
- 密码 `root`

### 1.3创建语句
#### 1.3.1 用户主表 - h_user

```sql
CREATE TABLE h_user
(
    user_id       bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_uuid     VARCHAR(255) NOT NULL COMMENT '用户身份标识(唯一)',
    username      varchar(255) NOT NULL COMMENT '用户名',
    password      varchar(255) NOT NULL COMMENT '密码',
    phone         varchar(20)  DEFAULT NULL COMMENT '手机号',
    mail          varchar(100) DEFAULT NULL COMMENT '邮箱',
    verify_status int(11) DEFAULT '0' COMMENT '审核状态（0:未审核，1:已通过，2:拒绝）',
    create_time   datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   datetime     DEFAULT NULL COMMENT '修改时间',
    del_flag      int(11) DEFAULT '0' COMMENT '删除标志（0：正常，1：已删除）',
    PRIMARY KEY (user_id),
    UNIQUE KEY user_uuid (user_uuid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';
```

#### 1.3.2 用户邮箱关联表 - h_user_mail
删除
```sql
CREATE TABLE h_user_mail
(
    user_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(255) NOT NULL COMMENT '用户名（关联h_user.username）',
    mail        VARCHAR(100) NOT NULL COMMENT '邮箱地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '修改时间',
    del_flag    INT(11) DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    PRIMARY KEY (user_id),
    UNIQUE KEY mail (mail),
    KEY         username (username),
    CONSTRAINT h_user_mail_ibfk_1 FOREIGN KEY (username) REFERENCES h_user (username)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户邮箱关联表';
```

#### 1.3.3 用户手机关联表 - h_user_phone
删除
```sql
CREATE TABLE h_user_phone
(
    user_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(255) NOT NULL COMMENT '用户名（关联h_user.username）',
    phone       VARCHAR(20)  NOT NULL COMMENT '手机号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME COMMENT '修改时间',
    del_flag    INT      DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    PRIMARY KEY (user_id),
    KEY         username (username),
    CONSTRAINT h_user_phone_ibfk_1 FOREIGN KEY (username) REFERENCES h_user (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户手机关联表';
```

#### 1.3.4 文件存储表 - h_file
原文件存储表
```sql
CREATE TABLE h_file
(
    file_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     bigint(20) NOT NULL COMMENT '用户ID（关联h_user.id）',
    file_name   VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path   VARCHAR(512) NOT NULL COMMENT '文件路径NAS存储路径',
    file_size   bigint(20) NOT NULL COMMENT '文件大小（字节）',
    is_complete TINYINT(1) DEFAULT 0 COMMENT '上传状态（0:未完成, 1:已完成）',
    hash_value  VARCHAR(64)  DEFAULT NULL COMMENT '文件哈希值（MD5/SHA）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '修改时间',
    del_flag    INT(11) DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    file_url    varchar(500) DEFAULT NULL COMMENT 'URL',
    PRIMARY KEY (file_id),
    KEY         user_id (user_id),
    CONSTRAINT h_file_ibfk_1 FOREIGN KEY (user_id) REFERENCES h_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件存储表';
```

更新后的文件存储表
```sql
CREATE TABLE h_file
(
    file_id             bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    file_uuid           VARCHAR(255) NOT NULL COMMENT '文件身份标识',
    file_path           VARCHAR(255) NOT NULL COMMENT '文件存放路径',
    user_uuid           bigint(20) NOT NULL COMMENT '用户ID(关联h_user.uuid)',
    task_uuid           bigint       DEFAULT NULL COMMENT '任务uuid 提交后更新',
    task_name           char(255)    DEFAULT NULL COMMENT '任务名称',
    model_name          varchar(255) DEFAULT NULL COMMENT '处理使用的模型',
    mask_path           varchar(255) DEFAULT NULL COMMENT '处理后的掩码文件存放路径',
    png_path            varchar(500) DEFAULT NULL COMMENT '处理后的结果文件存放路径',
    is_health           int(11) DEFAULT NULL COMMENT '健康状态评估',
    segmentation_result text         DEFAULT NULL COMMENT '分割结果提示',
    error_message       text         DEFAULT NULL COMMENT '错误信息',
    remark              text         DEFAULT NULL COMMENT '备注信息',
    is_complete         int(11) DEFAULT 0 COMMENT '处理状态（0:未完成, 1:处理中, 2:已完成, 3:发生错误）',
    create_time         DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME     DEFAULT NULL COMMENT '修改时间',
    del_flag            INT(11) DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    PRIMARY KEY (file_id),
    KEY                 user_uuid (user_uuid),
    UNIQUE KEY file_uuid (file_uuid),
    CONSTRAINT h_file_ibfk_1 FOREIGN KEY (user_uuid) REFERENCES h_user (user_uuid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件存储表';
```

#### 1.3.5 任务表 - h_task
删除
```sql
CREATE TABLE `h_task`
(
    `task_id`             bigint(20) NOT NULL AUTO_INCREMENT,
    `user_id`             bigint(20) DEFAULT NULL,
    `file_path`           varchar(255)       DEFAULT NULL,
    `completion_status`   varchar(50)        DEFAULT NULL,
    `segmentation_result` text,
    `error_message`       text,
    `create_time`         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag`            tinyint(1) DEFAULT '0',
    `remark`              text,
    `task_num`            int(11) DEFAULT NULL,
    `flag`                char(100)          DEFAULT NULL,
    `task_name`           char(255)          DEFAULT NULL,
    `model_name`          varchar(255)       DEFAULT NULL,
    `is_pulled`           tinyint(1) DEFAULT '0',
    PRIMARY KEY (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4
```

#### 1.3.6 任务关联文件表 - h_task_file
删除
```sql
CREATE TABLE `h_task_file`
(
    `id`        bigint(20) unsigned NOT NULL AUTO_INCREMENT,
    `task_id`   bigint(20) NOT NULL,
    `user_id`   bigint(20) NOT NULL,
    `file_name` varchar(255) NOT NULL,
    `file_path` varchar(500) DEFAULT NULL,
    `mask_name` varchar(255) DEFAULT NULL,
    `mask_path` varchar(500) DEFAULT NULL,
    `png_name`  varchar(255) DEFAULT NULL,
    `png_path`  varchar(500) DEFAULT NULL,
    `ishealth`  int(11) DEFAULT NULL,
    `file_url`  varchar(500) DEFAULT NULL COMMENT 'URL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `id` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2010228778386796545 DEFAULT CHARSET=utf8mb4
```

#### 1.3.7 处理模型配置表 - h_model
删除
```sql
CREATE TABLE h_model
(
    model_id    bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    model_name  VARCHAR(255) NOT NULL COMMENT '模型名称',
    model_path  VARCHAR(512) NOT NULL COMMENT '模型文件路径',
    model_env   VARCHAR(512) NOT NULL COMMENT '模型运行环境',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '修改时间',
    del_flag    INT(11) DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    PRIMARY KEY (model_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处理模型配置表';
```

### 1.4 部署

```docker
sudo docker run --name hp_mysql -p 23306:3306 -d -v /home/new_home/daihl/work/data/mysql:/var/lib/mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=healthplatform mysql:5.7.44
```

## **2.redis**

### 2.1 配置
- 修改绑定地址，将 `bind 127.0.0.1 -::1` 注释掉或改为 `bind 0.0.0.0` 允许远程连接
- 关闭保护模式，允许远程连接 `protected-mode no`
- 设置访问密码（强烈建议设置一个强密码）`requirepass root123`
- 启用 AOF 持久化（或 RDB，或两者都启用）`appendonly yes`
- 指定数据持久化目录（容器内的路径，与后续挂载卷对应） `dir /data`
- 非后台运行，Docker 容器需要前台运行 `daemonize no`

### 2.2 部署
```docker
docker run --name hp_redis -p 26379:6379 -v /home/new_home/daihl/work/data/redis:/data -v /home/new_home/daihl/work/data/redis_config/redis.conf:/etc/redis/redis.conf -d redis redis-server /etc/redis/redis.conf
```

## **3.minio**

### 3.1 下载
官网
```
https://docs.min.io/enterprise/aistor-object-store/installation/container/install/
```
镜像拉取
```docker
docker pull quay.io/minio/aistor/minio
```
### 3.2 部署
```docker
docker run -dt                                             \
  -p 29000:9000 -p 29001:9001                                \
  -v /home/new_home/daihl/work/data/minio/data:/mnt/data                            \
  -v /home/new_home/daihl/work/data/minio/minio.license:/minio.license              \
  --name "hp_minio"                                   \
  quay.io/minio/aistor/minio:latest minio server /mnt/data \
  --license /minio.license
```

## 二、后端服务

### **1.用户服务**

#### 1.1 简介
#### 1.2 流程设计
#### 1.3 api 接口
#### 1.4 部署
```docker
sudo docker run -p 28081:8081 -d --network hp_net --name hp_us hp_us
```

### **2.文件服务**

#### 2.1 简介
- 文件：文件的上传 下载 删除
- 任务：任务的创建 修改 删除
- 文件表：文件表的增 删 改 查
- 任务表：任务表的增 删 改 查
- 任务文件表：任务文件表的增 删 改 查
#### 2.2 流程设计
#### 2.3 api 接口

#### 2.4 部署
```docker
docker run -d -p 28082:8082 --name hp_fs --network hp_net -v /home/new_home/daihl/work/data/java_file_service:/app/storage --restart unless-stopped  hp_fs
```