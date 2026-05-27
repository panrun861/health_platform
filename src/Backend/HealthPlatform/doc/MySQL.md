# MySQL相关配置
## 一、简介
mysql中现在共有3张表 `h_user` `h_file` `h_task`
- `h_user` 用户主表 存储关于用户信息
- `h_file` 文件表   存储关于文件信息
- `h_task` 任务表   存储关于任务信息

## 二、账户与密码
- 用户名 `root`
- 密码 `root`

## 三、创建语句
### 1 用户主表 - h_user

```sql
CREATE TABLE h_user
(
    user_id       bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username      varchar(255) NOT NULL COMMENT '用户名',
    password      varchar(255) NOT NULL COMMENT '密码',
    phone         varchar(20)  DEFAULT NULL COMMENT '手机号',
    mail          varchar(100) DEFAULT NULL COMMENT '邮箱',
    verify_status int(11) DEFAULT '0' COMMENT '审核状态（0:未审核 1:已通过 2:拒绝）',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    del_flag      tinyint(1) DEFAULT 0 COMMENT '删除标志（0:正常 1:已删除）',
    PRIMARY KEY (user_id),
    UNIQUE KEY username (username)
) ENGINE=InnoDB AUTO_INCREMENT=1000000000 DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';
```

### 2 文件表 - h_file
```sql
CREATE TABLE h_file
(
    file_id             bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id             bigint(20) NOT NULL COMMENT '用户ID(关联h_user.id)',
    task_id             bigint(20) DEFAULT NULL COMMENT '任务id 提交后更新',
    file_path           VARCHAR(255) NOT NULL COMMENT '文件存放路径',
    file_size           bigint(20) NOT NULL COMMENT '文件大小（字节）',
    hash_value          VARCHAR(64)  DEFAULT NULL COMMENT '文件哈希值（MD5/SHA）',
    is_complete         int(11) DEFAULT 0 COMMENT '处理状态（0:未完成, 1:处理中, 2:已完成, 3:发生错误）',
    mask_path           varchar(500) DEFAULT '' COMMENT '掩码路径',
    png_path            varchar(500) DEFAULT '' COMMENT 'PNG路径',
    is_health           tinyint(1) DEFAULT '0' COMMENT '是否健康',
    segmentation_result text DEFAULT NULL COMMENT '分割结果',
    error_message       text DEFAULT NULL COMMENT '错误信息',
    create_time         DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NULL COMMENT '更新时间',
    del_flag            tinyint(1) DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    PRIMARY KEY (file_id),
    KEY                 user_id (user_id),
    CONSTRAINT h_file_ibfk_1 FOREIGN KEY (user_id) REFERENCES h_user (user_id)
) ENGINE=InnoDB AUTO_INCREMENT=1000000000 DEFAULT CHARSET=utf8mb4 COMMENT='文件表';
```

### 3 任务表 - h_task
```sql
CREATE TABLE h_task
(
    task_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     bigint(20) NOT NULL COMMENT '关联h_user.user_id',
    task_name   VARCHAR(255) DEFAULT NULL COMMENT '任务名称',
    task_type   VARCHAR(255) DEFAULT NULL COMMENT '任务类型',
    file_num    bigint(20) DEFAULT 0 COMMENT '文件数量',
    model_name  varchar(255) DEFAULT NULL COMMENT '处理使用的模型',
    is_complete int(11) DEFAULT 0 COMMENT '任务是否完成',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag    tinyint(1) DEFAULT 0 COMMENT '删除标志（0:正常, 1:已删除）',
    PRIMARY KEY (task_id),
    CONSTRAINT h_task_ibfk_1 FOREIGN KEY (user_id) REFERENCES h_user (user_id)
)ENGINE=InnoDB AUTO_INCREMENT=1000000000 DEFAULT CHARSET=utf8mb4 COMMENT='任务表';
```

## 四、部署
- 容器命名 MySQL的呃呃呃组件名称为`hp_mysql`
- 端口映射 MySQL的`3306`端口被映射到`23306`端口
- 持久化 容器内部地址被挂载到`/home/new_home/daihl/work/data/mysql`
```aiignore
sudo docker run --name hp_mysql \
-p 23306:3306 \
-d \
-v /home/new_home/daihl/work/data/mysql:/var/lib/mysql \
--restart unless-stopped \
-e MYSQL_ROOT_PASSWORD=root \
-e MYSQL_DATABASE=healthplatform mysql:5.7.44
```

进入docker中的mysql
```aiignore
docker exec -it hp_mysql mysql -u root -p
```